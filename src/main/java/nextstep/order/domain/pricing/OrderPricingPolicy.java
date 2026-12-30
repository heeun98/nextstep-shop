package nextstep.order.domain.pricing;

import lombok.RequiredArgsConstructor;
import nextstep.order.domain.Money;
import nextstep.order.domain.Order;
import org.springframework.stereotype.Component;

/**
 * 주문 금액 계산 규칙. 등급·쿠폰 할인과 배송비, 일요일 할인을 적용한다.
 * 쿠폰 사용 자격은 주문에 쿠폰을 적용하는 시점에 이미 검증됐다고 전제한다.
 * 리포지토리나 시계에 의존하지 않는 순수 계산이라 값만 넣어 테스트할 수 있다.
 */
@Component
@RequiredArgsConstructor
public class OrderPricingPolicy {

    private final GradeDiscountPolicy gradeDiscountPolicy;
    private final ShippingFeePolicy shippingFeePolicy;
    private final SundayDiscountPolicy sundayDiscountPolicy;

    /** 주문의 결제 금액(= 할인된 상품 금액 + 배송비 - 일요일 할인. 0원 미만이 되지 않는다)과 배송비. */
    public OrderPrice priceOf(Order order) {
        Money discountedItemTotal = discountedItemTotal(order);
        Money shippingFee = shippingFeePolicy.fee(order, discountedItemTotal);
        Money paymentTotal = discountedItemTotal
                .plus(shippingFee)
                .discount(sundayDiscountPolicy.discount(order.getOrderedAt()));
        return new OrderPrice(paymentTotal, shippingFee);
    }

    /** 상품 합계에 등급 할인, 쿠폰 할인을 차례로 적용한 금액. 배송비·일요일 할인은 아직 반영 전이다. */
    private Money discountedItemTotal(Order order) {
        Money gradeDiscounted = gradeDiscountPolicy.apply(order.getMemberGrade(), order.itemTotal());
        return order.getAppliedCoupon()
                .map(coupon -> new Money(coupon.benefit().applyDiscount(gradeDiscounted.value())))
                .orElse(gradeDiscounted);
    }
}