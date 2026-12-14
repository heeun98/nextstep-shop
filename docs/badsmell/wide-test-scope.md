# Bad Smell: 비즈니스 로직 하나를 검증하려고 유스케이스 전체를 호출하는 테스트

## 냄새를 느낀 순간

배송비 규칙(5만원 미만이면 3,000원)을 테스트하고 싶었는데,
테스트가 `order()` 전체를 호출하고 있었다.

```java
@Test
void 할인_후_금액이_5만원_미만이면_배송비_3000원이_붙는다() {
    // given — 배송비 하나 보자고 회원·상품을 저장하고
    Member member = memberRepository.save(aMember().grade(Grade.NORMAL).build());
    Product product = productRepository.save(aProduct().name("티셔츠").price(30_000).build());

    // when — 재고 차감, 결제, 메일 발송까지 전부 지나간다
    int orderMoney = orderService.order(member.getId(), List.of(product.getId()), List.of(1), null);

    // then
    assertThat(orderMoney).isEqualTo(33_000);
}
```

검증하고 싶은 것은 "금액 조건에 따른 배송비"뿐인데, 테스트의 범위는
**주문 유스케이스 전체**다. 테스트하고 싶은 범위와 실제로 실행되는
범위가 어긋나 있다.

## 증상

- 배송비 테스트인데 Fake 리포지토리 3개와 Fake 결제·메일 클라이언트까지
  준비해야 돌아간다. 테스트 픽스처가 검증 대상과 무관하게 무겁다.
- 테스트가 깨졌을 때 원인이 가격 규칙인지, 재고 차감인지, 주문 흐름인지
  테스트 이름만 보고 알 수 없다.
- 규칙 케이스(경계값, 등급별, 쿠폰 조합)가 늘어날수록 느리고 넓은
  테스트가 함께 늘어난다.

## 원인 — 테스트가 아니라 설계의 문제

가격 계산 규칙이 `OrderService`의 **private 메서드**로 갇혀 있었다.

```java
@Service
public class OrderService {

    public int order(Long memberId, List<Long> productIds, List<Integer> quantities, String couponCode) {
        // 조회 → 금액 계산 → 재고 차감 → 결제 → 메일
    }

    // 테스트하고 싶은 규칙들이 전부 private — 공식 입구는 order() 하나뿐
    private int calculateDiscountedTotal(Member member, int itemTotal, String couponCode) { ... }
    private int shippingFee(Member member, int total, boolean freeShipping) { ... }
    private int sundayDiscount() { ... }
}
```

private 메서드를 리플렉션으로 뚫거나 접근 제어자를 푸는 것은 해결이
아니라 증상 은폐다. **"테스트하기 어렵다"는 신호는 보통 "이 로직이
잘못된 곳에 산다"는 뜻이다.**

## 처방 — 규칙을 순수한 도메인 객체로 추출

가격 규칙을 리포지토리와 시계에 의존하지 않는 계산기로 분리했다.
쿠폰 조회와 현재 날짜 해석처럼 입출력이 필요한 일은 서비스가 해서
**값으로** 넘긴다.

```java
@Component
@RequiredArgsConstructor
public class OrderPriceCalculator {

    private final GradeDiscountPolicy gradeDiscountPolicy;

    /** 최종 결제 금액을 계산한다. 쿠폰이 없으면 null을 넘긴다. */
    public int calculate(Member member, int itemTotal, Coupon coupon, LocalDate orderDate) {
        int total = gradeDiscountPolicy.apply(member.getGrade(), itemTotal);
        boolean freeShipping = false;
        if (coupon != null) {
            validateCouponUsable(member, coupon);
            total = coupon.applyDiscount(total);
            freeShipping = coupon.qualifiesFreeShipping(itemTotal);
        }
        total += shippingFee(member, total, freeShipping);
        total -= sundayDiscount(orderDate);
        return total;
    }
}
```

이제 같은 규칙의 테스트는 저장도 Fake도 없이 값만 넣으면 된다.

```java
class OrderPriceCalculatorTest {

    private final OrderPriceCalculator calculator = new OrderPriceCalculator(new GradeDiscountPolicy());

    @Test
    void 할인_후_금액이_5만원_미만이면_배송비_3000원이_붙는다() {
        Member member = aMember().grade(Grade.NORMAL).build();

        assertThat(calculator.calculate(member, 30_000, null, 평일)).isEqualTo(33_000);
    }
}
```

`OrderServiceTest`는 주문 **흐름**(올바른 금액으로 결제·메일이 나가는지,
재고가 차감되는지, 주문 날짜가 계산에 반영되는지)만 검증하는 소수의
테스트로 줄었다. 가격 규칙이 바뀌어도 흐름 테스트는 깨지지 않는다.

## 교훈

- 테스트하고 싶은 범위보다 호출해야 하는 범위가 훨씬 넓다면,
  그 로직은 추출 후보다.
- 규칙(계산·판정)은 순수한 객체로 두고, 입출력(조회·시계·외부 호출)은
  서비스가 해결해 값으로 넘기면 테스트는 저절로 좁아진다.
- 넓은 테스트를 전부 없애라는 뜻은 아니다. 흐름을 통째로 확인하는
  테스트는 소수 남기고, 규칙의 세부 케이스는 좁은 테스트로 내린다.