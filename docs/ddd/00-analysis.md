# 00. 현황 분석 — DDD 리팩토링 시작점 (step3)

step2(쿠폰 리팩토링)까지 끝난 시점의 코드를 DDD 관점에서 조사한 기록.
코드는 바꾸지 않았다. 여기서 찾은 냄새가 이후 단계의 작업 목록이 된다.

## 1. 현재 구조

### 패키지 — 계층 우선(layer-first)

```
nextstep
 ├─ domain/          ← 계층이 1차 기준, 그 아래가 영역
 │   ├─ common/      BusinessRuleException
 │   ├─ member/      Member, Grade, MemberService, MemberReader, MemberRepository(포트)
 │   ├─ product/     Product, ProductService, ProductReader, ProductRepository(포트)
 │   ├─ coupon/      Coupon, CouponBenefit(sealed), CouponUsagePolicy, CouponService, CouponReader
 │   └─ order/       Order, OrderLine(s), AppliedCoupon, OrderCommand,
 │                   OrderService, CouponApplier,
 │                   OrderPricingPolicy, GradeDiscountPolicy, ShippingFeePolicy, SundayDiscountPolicy,
 │                   PaymentClient(포트), EmailSender(포트)
 ├─ infrastructure/  {member,product,coupon}: Entity + JpaRepository + RepositoryAdapter
 │                   order: LoggingPaymentClient, LoggingEmailSender
 └─ presentation/    영역별 Controller + Request/Response, GlobalExceptionHandler
```

### 모델과 연관관계

- 도메인 모델과 JPA 엔티티는 **이미 분리**되어 있다(XxxEntity ↔ 도메인, Adapter가 변환).
  `@ManyToOne` 같은 엔티티 간 객체 연관은 없다 — 테이블 간 FK도 없다.
- step2에서 애그리거트 간 객체 참조는 값 참조로 정리됐다:
  Order는 Member 대신 `Grade`, Product 대신 `OrderLine`(이름·가격 스냅샷),
  Coupon 대신 `AppliedCoupon`(code + benefit)을 보존한다.
  (상세: [coupon-order-concept-graph](../design/coupon-order-concept-graph.md))

### 테이블 소유권 (현재 DB)

| 테이블 | 쓰는 영역 | 비고 |
|---|---|---|
| member | member | card_no, email 포함 |
| product | product | |
| coupon | coupon | type/amount/rate 평면 구조 |
| (없음) | order | **Order는 저장되지 않는다** — 주문은 트랜잭션 안에서 태어나고 죽는다 |

## 2. 냄새 목록 (스킬 체크리스트 기준)

### S1. 계층 우선 구조 — 컨텍스트 경계가 없다 ★ 주 타깃

`domain/order`를 고치는 사람과 `infrastructure/order`, `presentation/order`를
고치는 사람은 같은 사람이고 같은 이유로 고친다. 그런데 패키지는 그 셋을
갈라놓고, 대신 **서로 다른 이유로 바뀌는** member·product·coupon·order를
`domain/` 한 지붕 아래 모아놨다. 변경의 축과 패키지의 축이 어긋나 있다.

또한 경계를 강제하는 장치가 없어서 지금은 규율로만 버틴다:
- order가 coupon의 `CouponReader`(내부 조회 구현체)를 직접 쓴다.
- 어떤 패키지든 다른 패키지의 아무 클래스나 import할 수 있고, 어겨도
  컴파일·테스트가 막지 않는다 (ArchUnit/Modulith 부재).

### S2. 다른 컨텍스트의 내부(Reader/도메인 모델)를 직접 사용

OrderService(와 CouponApplier)가 member·product·coupon의 **Reader와 도메인
객체 전체**를 받아 쓴다. 공개 창구(api/Facade)가 없으니 소비자가 상대
컨텍스트의 안방까지 들어가는 구조다. 예:

- `CouponApplier` → `couponReader.read(code)` → **Coupon 애그리거트 전체**를
  받아 getCode/getBenefit만 뽑아 쓴다. 필요한 건 혜택 정보뿐.
- `OrderService` → `memberReader.read(id)` → Member 전체(cardNo, email 포함).
  주문·결제·알림에 각각 쓰이지만 어쨌든 애그리거트 통째다.

### S3. 한 트랜잭션에서 여러 애그리거트 수정 + 외부 호출

`OrderService.order()` 하나의 `@Transactional` 안에서:

1. Product N개의 재고를 차감·저장 (**애그리거트 N개 수정**)
2. 결제 외부 호출 (`paymentClient.pay`)
3. 메일 발송 (`emailSender.send`)

규칙("한 트랜잭션 한 애그리거트, 나머지는 이벤트") 위반이자, 외부
호출이 트랜잭션 안에 있어 결제가 느리면 DB 커넥션을 물고 늘어진다.
메일은 전형적인 도메인 이벤트(`OrderPlaced`) 후보. 재고 차감은 토이
규모에선 동기 유지가 현실적일 수 있다 — 전술 설계에서 결정할 것.

### S4. 원시 타입 집착 — 값 객체 후보

| 현재 | 후보 | 근거 |
|---|---|---|
| `int price, total, amount, fee` 사방에 | `Money` | 음수 방지, 할인·배송비 연산의 의미 부여. 정액 쿠폰이 합계보다 크면 음수 총액이 되는 알려진 구멍(OrderCoupon 시절부터)도 여기서 막힌다 |
| `String cardNo` | `CardNumber` 또는 결제 컨텍스트로 이동 | 형식 검증 없음. 애초에 회원이 카드번호를 드는 게 맞는지도 의문(아래 S6) |
| `String email` | `Email` | 형식 검증 없음 |
| `String couponCode` | `CouponCode` | 쿠폰의 식별자인데 어디서나 맨 String |
| `Long memberId/productId` | `MemberId/ProductId` | ID 참조로 갈 때 타입 안전성. 토이 규모에선 과할 수 있음 — 전술 설계에서 결정 |

### S5. 스냅샷 — 해소됨, 단 저장이 없다

주문 시점 사실(등급·상품·쿠폰·날짜)은 step2에서 전부 값으로 박제됐다.
남은 것은 **Order가 영속되지 않는다**는 사실: "주문 내역 조회" 요구가
오는 순간 orders/order_line 테이블과 Order 저장이 필요하다
(design/order-snapshot-and-model-separation.md에 시나리오 기록됨).
DDD 구조 전환 시 order 컨텍스트의 소유 테이블로 함께 설계할 것.

### S6. 자리가 애매한 조각들 (컨텍스트 분류 숙제)

- **`cardNo`가 Member에** — 결제 수단 정보가 회원 애그리거트에 있다.
  결제(payment)는 Generic 서브도메인 후보인데 소유 데이터가 member에 섞임.
- **PaymentClient, EmailSender 포트가 domain/order에** — 결제·알림은
  주문의 내부 개념이 아니라 별도 Generic 영역(또는 order의 인프라 의존)이다.
- **GradeDiscountPolicy가 order에** — "등급별 할인율"은 회원 정책인가
  주문 정책인가? 현재는 주문 금액 계산의 일부로 order 소속. 유지가
  자연스러워 보이지만 용어집 만들 때 재검토.

### 해당 없음 (이미 깨끗한 항목)

- ~~다른 애그리거트를 객체로 참조~~ → step2에서 값 참조로 정리됨
- ~~서비스가 자식 엔티티 직접 수정~~ → 루트(Product, Member) 경유만 존재
- ~~다른 컨텍스트 테이블 직접 조회/JOIN~~ → FK도 JOIN도 없음

## 3. 다음 단계로 가져갈 질문

전략 설계(2단계)에서 사용자와 결정할 것:

1. 컨텍스트 후보는 member / product / coupon / order 4개로 보이는데,
   **결제·알림을 order 안에 둘지, 별도 영역으로 뺄지** (현재 규모에선
   포트 2개뿐이라 order 내부 유지가 유력).
2. Core는 무엇인가 — 쇼핑몰에서 차별화 지점을 주문(할인·배송비 규칙
   조합)으로 볼지, 쿠폰으로 볼지.
3. 컨텍스트 간 통신: 지금의 동기 호출(Reader 직접) 중 무엇을 api/
   Facade로 감싸고, 무엇을 이벤트로 바꿀지 (메일이 1순위 이벤트 후보).
4. ID 타입 값 객체(MemberId 등)까지 갈지, Money·Email 수준에서 멈출지.
