package nextstep.domain.coupon;

import lombok.Getter;

/** 쿠폰. 정체(id, code)와 혜택으로 이루어진다. JPA에 의존하지 않는 순수 도메인 모델이다. */
@Getter
public class Coupon {

    private Long id;
    private final String code;
    private final CouponBenefit benefit;

    public Coupon(Long id, String code, CouponBenefit benefit) {
        this.id = id;
        this.code = code;
        this.benefit = benefit;
    }

    public Coupon(String code, CouponBenefit benefit) {
        this(null, code, benefit);
    }
}