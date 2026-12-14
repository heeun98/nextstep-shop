package nextstep.domain.order;

import lombok.Getter;
import nextstep.domain.coupon.Coupon;
import nextstep.domain.member.Member;

import java.time.LocalDate;
import java.util.Optional;

/** 주문. 주문자와 주문 항목, 적용할 쿠폰, 주문 날짜를 묶는다. 아직 저장하지 않는 순수 도메인 모델이다. */
@Getter
public class Order {

    private final Member member;
    private final OrderLines orderLines;
    private final Coupon coupon;    // 없으면 null. 밖으로는 Optional로만 나간다.
    private final LocalDate orderedAt;

    public Order(Member member, OrderLines orderLines, Optional<Coupon> coupon, LocalDate orderedAt) {
        this.member = member;
        this.orderLines = orderLines;
        this.coupon = coupon.orElse(null);
        this.orderedAt = orderedAt;
    }

    public Optional<Coupon> getCoupon() {
        return Optional.ofNullable(coupon);
    }

    /** 상품 금액 합계 (할인 전). 재고가 모자라면 주문할 수 없다. */
    public int itemTotal() {
        return orderLines.totalAmount();
    }

    public void decreaseStocks() {
        orderLines.decreaseStocks();
    }
}