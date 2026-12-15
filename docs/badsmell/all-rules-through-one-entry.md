# Bad Smell: 모든 규칙 검증이 조합 입구 하나를 통과하는 테스트

## 냄새를 느낀 순간

`OrderPricingPolicy`의 public 메서드는 `paymentTotalOf` 하나다. 등급 할인,
쿠폰, 배송비, 일요일 할인이 전부 private으로 숨어 있고, 테스트 8개가
모두 이 입구 하나로 들어간다.

```java
@Test
void 할인_후_금액이_5만원_미만이면_배송비_3000원이_붙는다() {
    Member member = aMember().grade(Grade.NORMAL).build();

    // 배송비 하나 보자고 등급 할인 → 쿠폰 → 배송비 → 일요일 할인 전체를 지나간다
    assertThat(pricingPolicy.paymentTotalOf(orderOf(member, 30_000, null, 평일))).isEqualTo(33_000);
}
```

검증하고 싶은 것은 배송비 규칙 하나인데, 실행되는 것은 금액 계산
공식 전체다. 등급 할인 로직이 깨지면 배송비 테스트도 같이 깨진다 —
**테스트가 실패한 위치와 고장 난 규칙이 어긋날 수 있다.**

## 증상

- 규칙 하나를 검증하려고 나머지 규칙을 전부 중립화해야 한다.
  등급 테스트는 배송비가 안 붙게 60,000원을 고르고, 모든 테스트가
  일요일을 피해 평일로 고정한다. 픽스처의 숫자마다 숨은 의도가 생긴다.
- 규칙이 하나 늘 때마다 기존 테스트 전부가 "새 규칙을 피해 가는지"
  다시 점검 대상이 된다. 조합은 곱으로 늘어난다.
- 가장 복잡한 규칙일수록 격리 테스트가 없다. 배송비는 할인 후 금액,
  VIP 여부, 쿠폰 자격(이건 할인 **전** 합계 기준) 세 입력이 얽힌
  규칙인데, 전체 공식을 통해서만 검증되고 있었다.

## 원인 — private 메서드는 테스트 단위가 아니다

규칙들이 `OrderPricingPolicy`의 **private 메서드**로 갇혀 있었다.
private을 열거나 리플렉션으로 뚫는 것은 캡슐화를 테스트 편의에 파는
것이라 해결이 아니다. [wide-test-scope](wide-test-scope.md)와 같은
구조의 신호다: **"격리해서 테스트하고 싶은데 입구가 없다"는 것은
그 규칙이 자기 객체를 가질 때가 됐다는 뜻이다.**

이 코드베이스는 이미 선례가 있다. 등급 할인은 `GradeDiscountPolicy`로,
쿠폰 할인은 `OrderCoupon`으로 추출되어 각자 전용 테스트를 갖고 있었다.
배송비만 private으로 남아 있었다.

## 처방 — 격리가 필요한 규칙을 일급 객체로 승격

배송비 판정을 `ShippingFeePolicy`로 추출했다.

```java
@Component
public class ShippingFeePolicy {

    public int fee(Order order, int discountedItemTotal) {
        if (discountedItemTotal >= 50000 || order.getMemberGrade().isVip() || hasFreeShipping(order)) {
            return 0;
        }
        return 3000;
    }
}
```

이제 배송비의 세부 케이스(경계값 5만원, VIP 면제, 쿠폰 면제, 1만원 미만
쿠폰 미적용, 할인 전·후 기준 금액 차이)는 `ShippingFeePolicyTest`에서
다른 규칙을 거치지 않고 검증한다.

`OrderPricingPolicyTest`는 4개로 줄었고 역할이 바뀌었다 — 각 규칙이
맞는지가 아니라 **규칙들이 올바른 순서로 조합되는지**(배송비가 할인
*후* 금액 기준으로 부과되는지, 일요일 할인이 마지막에 빠지는지)만
검증한다. 조합은 입구에만 존재하므로, 그것이 입구 테스트의 몫이다.

## 교훈

- public 입구가 하나라는 것 자체는 smell이 아니다. 문제는 **세부 규칙의
  경계값까지 전부 입구로 검증**할 때 생긴다. 규칙의 세부는 규칙의
  테스트로, 입구는 조합 검증으로.
- 추출 우선순위는 복잡도가 정한다. 입력이 여럿 얽히고 경계값이 많은
  규칙(배송비)은 승격하고, 두 줄짜리 규칙(일요일 할인)은 private으로
  남겨도 된다. 전부 쪼개는 것은 과설계다.
- 테스트 픽스처의 숫자에 "다른 규칙을 피하려는 의도"가 숨기 시작하면
  (배송비를 피한 60,000원), 그 다른 규칙은 격리 후보다.