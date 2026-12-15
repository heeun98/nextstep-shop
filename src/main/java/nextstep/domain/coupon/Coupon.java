package nextstep.domain.coupon;

import lombok.Getter;

/** 쿠폰. JPA에 의존하지 않는 순수 도메인 모델이다. */
@Getter
public class Coupon {

    private Long id;
    private final String code;
    private final CouponType type;
    private final int amount;
    private final int rate;

    public Coupon(Long id, String code, CouponType type, int amount, int rate) {
        this.id = id;
        this.code = code;
        this.type = type;
        this.amount = amount;
        this.rate = rate;
    }

    public Coupon(String code, CouponType type, int amount, int rate) {
        this(null, code, type, amount, rate);
    }
}
