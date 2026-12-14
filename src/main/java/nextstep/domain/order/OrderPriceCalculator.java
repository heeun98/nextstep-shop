package nextstep.domain.order;

import lombok.RequiredArgsConstructor;
import nextstep.domain.common.BusinessRuleException;
import nextstep.domain.coupon.Coupon;
import nextstep.domain.member.Member;
import org.springframework.stereotype.Component;

import java.time.DayOfWeek;
import java.time.LocalDate;

/**
 * 주문 금액 계산 규칙. 등급·쿠폰 할인과 배송비, 일요일 할인을 적용한다.
 * 리포지토리나 시계에 의존하지 않는 순수 계산이라 값만 넣어 테스트할 수 있다.
 */
@Component
@RequiredArgsConstructor
public class OrderPriceCalculator {

    private final GradeDiscountPolicy gradeDiscountPolicy;

    /** 주문의 최종 결제 금액을 계산한다. */
    public int calculate(Order order) {
        Member member = order.getMember();
        int itemTotal = order.itemTotal();
        int gradeDiscounted = gradeDiscountPolicy.apply(member.getGrade(), itemTotal);
        int total = order.getCoupon()
                .map(coupon -> applyCoupon(member, gradeDiscounted, coupon))
                .orElse(gradeDiscounted);
        boolean freeShipping = order.getCoupon()
                .map(coupon -> coupon.qualifiesFreeShipping(itemTotal))
                .orElse(false);
        total += shippingFee(member, total, freeShipping);
        total -= sundayDiscount(order.getOrderedAt());
        return total;
    }

    private int applyCoupon(Member member, int total, Coupon coupon) {
        validateCouponUsable(member, coupon);
        return coupon.applyDiscount(total);
    }

    private void validateCouponUsable(Member member, Coupon coupon) {
        if (coupon.isFreeShipping() && member.isVip()) {
            throw new BusinessRuleException("VIP 회원은 무료 배송 쿠폰을 사용할 수 없습니다.");
        }
    }

    /** 할인 후 금액이 50,000원 미만이면 배송비 3,000원. VIP와 무료 배송 쿠폰은 면제. */
    private int shippingFee(Member member, int total, boolean freeShipping) {
        if (total < 50000 && !member.isVip() && !freeShipping) {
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