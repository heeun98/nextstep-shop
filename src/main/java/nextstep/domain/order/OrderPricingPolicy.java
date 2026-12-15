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

    /** 주문의 최종 결제 금액을 계산한다. */
    public int apply(Order order) {
        Grade grade = order.getMemberGrade();
        int itemTotal = order.itemTotal();
        int gradeDiscounted = gradeDiscountPolicy.apply(grade, itemTotal);
        int total = order.getCoupon()
                .map(coupon -> applyCoupon(grade, gradeDiscounted, coupon))
                .orElse(gradeDiscounted);
        boolean freeShipping = order.getCoupon()
                .map(coupon -> coupon.qualifiesFreeShipping(itemTotal))
                .orElse(false);
        total += shippingFee(grade, total, freeShipping);
        total -= sundayDiscount(order.getOrderedAt());
        return total;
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

    /** 할인 후 금액이 50,000원 미만이면 배송비 3,000원. VIP와 무료 배송 쿠폰은 면제. */
    private int shippingFee(Grade grade, int total, boolean freeShipping) {
        if (total < 50000 && !grade.isVip() && !freeShipping) {
            return 3000;
        }
        return 0;
    }

    private int sundayDiscount(LocalDate orderDate) {
        if (orderDate.getDayOfWeek() == DayOfWeek.SUNDAY) {
            return 1000;
        }
        return 0;
    }
}
