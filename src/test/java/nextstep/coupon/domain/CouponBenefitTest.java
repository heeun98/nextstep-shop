package nextstep.coupon.domain;

import org.junit.jupiter.api.Test;

import static nextstep.fixture.CouponBuilder.aCoupon;
import static org.assertj.core.api.Assertions.assertThat;

class CouponBenefitTest {

    @Test
    void 정액_쿠폰은_금액을_그대로_뺀다() {
        CouponBenefit benefit = aCoupon().fixedAmount(5_000).buildBenefit();

        assertThat(benefit.applyDiscount(30_000)).isEqualTo(25_000);
    }

    @Test
    void 정액_쿠폰의_할인이_금액보다_크면_0원까지만_할인한다() {
        CouponBenefit benefit = aCoupon().fixedAmount(20_000).buildBenefit();

        assertThat(benefit.applyDiscount(10_000)).isEqualTo(0);
    }

    @Test
    void 정률_쿠폰은_비율만큼_할인한다() {
        CouponBenefit benefit = aCoupon().rate(10).buildBenefit();

        assertThat(benefit.applyDiscount(30_000)).isEqualTo(27_000);
    }

    @Test
    void 한도_정률_쿠폰은_할인액이_한도를_넘으면_한도까지만_할인한다() {
        CouponBenefit benefit = aCoupon().rate(20).limit(10_000).buildBenefit();

        assertThat(benefit.applyDiscount(57_000)).isEqualTo(47_000);
    }

    @Test
    void 한도_정률_쿠폰은_할인액이_한도_이하면_할인율대로_할인한다() {
        CouponBenefit benefit = aCoupon().rate(20).limit(10_000).buildBenefit();

        assertThat(benefit.applyDiscount(30_000)).isEqualTo(24_000);
    }

    @Test
    void 무료_배송_쿠폰은_금액을_바꾸지_않는다() {
        CouponBenefit benefit = aCoupon().freeShipping().buildBenefit();

        assertThat(benefit.applyDiscount(30_000)).isEqualTo(30_000);
        assertThat(benefit.isFreeShipping()).isTrue();
    }
}
