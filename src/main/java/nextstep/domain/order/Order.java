package nextstep.domain.order;

import lombok.Getter;
import nextstep.domain.coupon.CouponBenefit;
import nextstep.domain.member.Grade;

import java.time.LocalDate;
import java.util.Optional;

/**
 * 주문. 주문 시점의 사실(당시 회원 등급, 상품 스냅샷, 적용 쿠폰, 주문 날짜)을
 * 값으로 보존한다. 다른 애그리거트를 참조하지 않는 불변 모델이다.
 */
@Getter
public class Order {

    private final Grade memberGrade;    // 주문 당시 회원 등급
    private final OrderLines orderLines;
    private final CouponBenefit coupon; // 없으면 null. 밖으로는 Optional로만 나간다.
    private final LocalDate orderedAt;

    public Order(Grade memberGrade, OrderLines orderLines, Optional<CouponBenefit> coupon, LocalDate orderedAt) {
        this.memberGrade = memberGrade;
        this.orderLines = orderLines;
        this.coupon = coupon.orElse(null);
        this.orderedAt = orderedAt;
    }

    public Optional<CouponBenefit> getCoupon() {
        return Optional.ofNullable(coupon);
    }

    /** 상품 금액 합계 (할인 전) */
    public int itemTotal() {
        return orderLines.totalAmount();
    }
}
