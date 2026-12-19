package nextstep.coupon.domain;

import org.junit.jupiter.api.Test;

import static nextstep.fixture.CouponBuilder.aCoupon;
import static org.assertj.core.api.Assertions.assertThat;

class CouponTest {

    @Test
    void 할인_한도와_함께_만든_쿠폰은_한도를_보존한다() {
        Coupon coupon = new Coupon("CAP10K", CouponType.FIXED_RATE, 0, 20, 10_000);

        assertThat(coupon.getDiscountLimit()).isEqualTo(10_000);
    }

    @Test
    void 한도_없이_만든_쿠폰의_할인_한도는_없다() {
        Coupon coupon = aCoupon().rate(10).build();

        assertThat(coupon.getDiscountLimit()).isNull();
    }
}