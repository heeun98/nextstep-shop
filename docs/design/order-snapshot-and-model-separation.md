# 모델이 갈라서는 순간: 주문 스냅샷과 도메인·영속성 모델 분리

지금은 `Product`가 영속성 모델(@Entity)과 도메인 모델을 한 클래스로 겸직하고
있고, 그걸로 충분하다. 이 문서는 **"언제 분리해야 하는가"의 신호가 실제로
어떻게 오는지**를, 이 코드베이스의 가장 가까운 미래 시나리오로 미리 걸어가 본다.

## 현재 구조 — 살아있는 참조

`OrderLine`은 `Product` 객체 자체를 들고 있다.

```java
public class OrderLine {

    private final Product product;   // 살아있는 Product를 참조
    private final int quantity;

    public int amount() {
        return product.orderAmount(quantity);   // 금액은 매번 Product에게 물어본다
    }
}
```

주문 금액은 저장되지 않고, 물어볼 때마다 `Product`의 **현재 가격**으로
계산된다. 지금은 주문이 트랜잭션 안에서 태어나고 죽기 때문에
(결제하고 반환하면 끝) 아무 문제가 없다.

## 요구사항이 온다: "주문 내역을 저장하고 조회하게 해주세요"

가장 순진한 구현은 지금의 `Order`/`OrderLine`에 `@Entity`를 붙이고
`Product`를 `@ManyToOne`으로 매핑하는 것이다.

```java
@Entity
public class OrderLine {

    @ManyToOne
    private Product product;   // ← 여전히 살아있는 참조

    private int quantity;
}
```

이렇게 하면 버그가 하나 심어진다. 시간 순서로 따라가 보자.

| 시점 | 사건 | 주문 내역 조회 결과 |
|---|---|---|
| 12/14 | 회원이 60,000원짜리 코트를 주문. 57,000원 결제(골드 5% 할인) | 57,000원 ✓ |
| 12/20 | 운영자가 코트 가격을 80,000원으로 인상 | **76,000원 ✗** |
| 12/25 | 코트 판매 종료, 상품 삭제 시도 | 주문이 참조 중이라 삭제 불가, 혹은 주문이 깨짐 |

12/14에 57,000원을 결제했다는 사실은 **과거에 일어난 불변의 사건**인데,
`amount()`가 살아있는 `Product`의 현재 가격을 물어보기 때문에 조회할 때마다
답이 달라진다. 결제 금액과 주문 내역이 어긋나는 순간 이건 장애다.

근본 원인: **주문 항목에 필요한 것은 "지금의 상품"이 아니라 "주문 시점의
상품"이다.** 두 개는 다른 개념인데 한 객체로 때우고 있었던 것이다.

## 처방 — 주문 시점의 값을 스냅샷

`OrderLine`이 `Product`를 참조하는 대신, 주문 시점의 상품명과 가격을
**값으로 복사해서** 담는다.

```java
/** 주문 항목. 주문 시점의 상품 정보를 값으로 보존한다. */
public class OrderLine {

    private final String productName;   // 주문 당시 상품명
    private final int price;            // 주문 당시 가격
    private final int quantity;

    public int amount() {
        return price * quantity;        // 이제 아무에게도 물어보지 않는다
    }
}
```

- 상품 가격이 바뀌어도, 상품이 삭제되어도 주문 내역은 흔들리지 않는다.
- `OrderLine`은 완전한 값 객체가 된다. 재고 차감(`decreaseStock`)은 살아있는
  `Product`에 보내야 하는 메시지이므로 주문 **생성 시점**에 서비스가 처리하고,
  `OrderLine`의 책임에서 빠진다.

## 그래서 모델이 갈라진다

이 시점의 테이블은 이렇게 생긴다.

```sql
CREATE TABLE orders (
    id         BIGINT PRIMARY KEY,
    member_id  BIGINT,       -- 다른 애그리거트는 id로만 참조
    total      INTEGER,
    ordered_at DATE
);

CREATE TABLE order_line (
    id           BIGINT PRIMARY KEY,
    orders_id    BIGINT,
    product_name VARCHAR(255),   -- Product 테이블의 FK가 아니라
    price        INTEGER,        -- 주문 시점 값의 복사본
    quantity     INTEGER
);
```

여기서 도메인 모델과 영속성 모델의 차이가 **필요에 의해** 드러난다.

| | 도메인 모델 (domain) | 영속성 모델 (infrastructure) |
|---|---|---|
| Order | `Member`, `OrderLines`, `Coupon` 객체를 품은 애그리거트 루트 | `member_id` 외래키만 가진 `OrderEntity` |
| OrderLine | 불변 값 객체, 식별자 없음 | PK가 필요한 `OrderLineEntity` 행 |
| 관심사 | 불변식("항목 합계 = 주문 금액") | 테이블 모양, 조인, 지연 로딩 |

도메인 `OrderLine`은 불변 값 객체이고 싶은데 JPA 엔티티는 기본 생성자와
가변성을 요구하고, 도메인 `Order`는 `Member` 객체를 들고 싶은데 테이블은
`member_id`만 저장한다. **같은 클래스가 두 요구를 동시에 만족할 수 없게
되는 지점** — 여기가 분리의 신호다.

```
domain/order/                    infrastructure/order/
  Order        ◄── 매핑 ──►        OrderEntity
  OrderLines                       OrderLineEntity
  OrderLine                        OrderRepositoryAdapter
```

`Product`는 어떤가? 주문이 상품을 스냅샷으로 복사해 가면서 `Product`는
"현재 판매 중인 상품"이라는 자기 애그리거트의 책임만 남는다. 도메인 모양과
테이블 모양이 여전히 1:1이라면 `Product`는 계속 겸직해도 된다.
**분리는 전염되는 규칙이 아니라 모델마다 따로 판단하는 것이다.**

## 교훈

- 살아있는 참조와 시점 스냅샷은 다른 개념이다. "과거의 사실"을 담는 모델이
  현재 상태를 참조하고 있다면 시한폭탄이다.
- 도메인·영속성 모델 분리는 순수성을 위해 미리 하는 게 아니라, **한 클래스가
  두 모델의 요구를 동시에 만족할 수 없게 될 때** 한다. 그 전까지 겸직은
  비용이 더 싼 정상적인 선택이다.
- 지금 할 일은 분리가 아니라 준비다: 비즈니스 로직을 도메인 객체에 모으고
  (`Order`, `OrderLines`, `OrderPriceCalculator`), 패키지를 `domain`과
  `infrastructure`로 나눠 두면, 갈라설 때 옮길 짐이 가볍다.