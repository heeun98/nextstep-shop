package nextstep.fixture;

import nextstep.coupon.domain.Coupon;
import nextstep.coupon.domain.CouponBenefit;
import nextstep.coupon.domain.CouponType;
import nextstep.order.domain.AppliedCoupon;

/**
 * 테스트용 쿠폰 빌더. 쿠폰 종류는 빌더 안에 숨긴다.
 * 쿠폰 종류의 표현이 바뀌어도 이 클래스만 고치면 된다.
 * <pre>
 * Coupon fixed    = aCoupon().fixedAmount(6_000).build();   // 정액
 * Coupon rate     = aCoupon().rate(10).build();             // 정률 10%
 * Coupon shipping = aCoupon().freeShipping().build();       // 무료 배송
 * </pre>
 */
public class CouponBuilder {

    private String code = "COUPON-001";
    private CouponType type = CouponType.FIXED_AMOUNT;
    private int amount = 1_000;
    private int rate = 0;
    private Integer limit;

    public static CouponBuilder aCoupon() {
        return new CouponBuilder();
    }

    public CouponBuilder code(String code) {
        this.code = code;
        return this;
    }

    public CouponBuilder fixedAmount(int amount) {
        this.type = CouponType.FIXED_AMOUNT;
        this.amount = amount;
        this.rate = 0;
        return this;
    }

    public CouponBuilder rate(int rate) {
        this.type = CouponType.FIXED_RATE;
        this.rate = rate;
        this.amount = 0;
        return this;
    }

    public CouponBuilder freeShipping() {
        this.type = CouponType.FREE_SHIPPING;
        this.amount = 0;
        this.rate = 0;
        return this;
    }

    /** 할인 한도(원). 정률 쿠폰에서만 의미가 있다. */
    public CouponBuilder limit(int limit) {
        this.limit = limit;
        return this;
    }

    public Coupon build() {
        return new Coupon(code, type, amount, rate, limit);
    }

    /** 쿠폰이 주는 혜택 값으로 만든다. */
    public CouponBenefit buildBenefit() {
        return CouponBenefit.from(type, amount, rate, limit);
    }

    /** 주문에 적용한 쿠폰 기록으로 만든다. */
    public AppliedCoupon buildApplied() {
        return new AppliedCoupon(code, buildBenefit());
    }
}