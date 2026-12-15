package nextstep.domain.order;

import lombok.RequiredArgsConstructor;
import nextstep.domain.common.BusinessRuleException;
import nextstep.domain.member.Grade;
import org.springframework.stereotype.Component;

import java.time.DayOfWeek;
import java.time.LocalDate;

/**
 * 주문 금액 계산 규칙. 등급·쿠폰 할인과 배송비, 일요일 할인을 적용한다.
 * 리포지토리나 시계에 의존하지 않는 순수 계산이라 값만 넣어 테스트할 수 있다.
 */
@Component
@RequiredArgsConstructor
public class OrderPricingPolicy {

    private final GradeDiscountPolicy gradeDiscountPolicy;

    /** 주문의 최종 결제 금액 = 할인된 상품 금액 + 배송비 - 일요일 할인 */
    public int paymentTotalOf(Order order) {
        int discountedItemTotal = discountedItemTotal(order);
        return discountedItemTotal + shippingFee(order, discountedItemTotal) - sundayDiscount(order.getOrderedAt());
    }

    /** 상품 합계에 등급 할인, 쿠폰 할인을 차례로 적용한 금액. 배송비·일요일 할인은 아직 반영 전이다. */
    private int discountedItemTotal(Order order) {
        int gradeDiscounted = gradeDiscountPolicy.apply(order.getMemberGrade(), order.itemTotal());
        return order.getCoupon()
                .map(coupon -> applyCoupon(order.getMemberGrade(), gradeDiscounted, coupon))
                .orElse(gradeDiscounted);
    }

    private int applyCoupon(Grade grade, int total, OrderCoupon coupon) {
        validateCouponUsable(grade, coupon);
        return coupon.applyDiscount(total);
    }

    private void validateCouponUsable(Grade grade, OrderCoupon coupon) {
        if (coupon.isFreeShipping() && grade.isVip()) {
            throw new BusinessRuleException("VIP 회원은 무료 배송 쿠폰을 사용할 수 없습니다.");
        }
    }

    /** 할인된 상품 금액이 50,000원 미만이면 배송비 3,000원. VIP와 무료 배송 쿠폰은 면제. */
    private int shippingFee(Order order, int discountedItemTotal) {
        if (discountedItemTotal >= 50000 || order.getMemberGrade().isVip() || hasFreeShipping(order)) {
            return 0;
        }
        return 3000;
    }

    /** 무료 배송 쿠폰 적용 여부. 할인 전 상품 합계 기준으로 판단한다. */
    private boolean hasFreeShipping(Order order) {
        return order.getCoupon()
                .map(coupon -> coupon.qualifiesFreeShipping(order.itemTotal()))
                .orElse(false);
    }

    private int sundayDiscount(LocalDate orderDate) {
        if (orderDate.getDayOfWeek() == DayOfWeek.SUNDAY) {
            return 1000;
        }
        return 0;
    }
}
