package nextstep.order.domain.pricing;

import nextstep.order.domain.Money;
import nextstep.order.domain.Order;
import org.springframework.stereotype.Component;

/**
 * 배송비 정책. 할인된 상품 금액이 50,000원 미만이면 3,000원을 부과한다.
 * VIP와 무료 배송 쿠폰은 면제. 단, 쿠폰 자격은 할인 전 상품 합계 기준으로 판단한다.
 */
@Component
public class ShippingFeePolicy {

    public Money fee(Order order, Money discountedItemTotal) {
        if (discountedItemTotal.isAtLeast(new Money(50000)) || order.getMemberGrade().isVip() || hasFreeShipping(order)) {
            return Money.ZERO;
        }
        return new Money(3000);
    }

    /** 무료 배송 쿠폰 적용 여부. 할인 전 상품 합계가 10,000원 이상일 때만 적용한다. */
    private boolean hasFreeShipping(Order order) {
        return (order.getAppliedCoupon().map(coupon -> coupon.benefit().isFreeShipping()).orElse(false))
                && order.itemTotal().isAtLeast(new Money(10000));
    }
}