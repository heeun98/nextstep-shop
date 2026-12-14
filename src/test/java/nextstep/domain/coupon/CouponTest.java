package nextstep.domain.coupon;

import org.junit.jupiter.api.Test;

import static nextstep.fixture.CouponBuilder.aCoupon;
import static org.assertj.core.api.Assertions.assertThat;

class CouponTest {

    @Test
    void 정액_쿠폰은_금액을_그대로_뺀다() {
        Coupon coupon = aCoupon().fixedAmount(5_000).build();

        assertThat(coupon.applyDiscount(30_000)).isEqualTo(25_000);
    }

    @Test
    void 정률_쿠폰은_비율만큼_할인한다() {
        Coupon coupon = aCoupon().rate(10).build();

        assertThat(coupon.applyDiscount(30_000)).isEqualTo(27_000);
    }

    @Test
    void 무료_배송_쿠폰은_금액을_바꾸지_않는다() {
        Coupon coupon = aCoupon().freeShipping().build();

        assertThat(coupon.applyDiscount(30_000)).isEqualTo(30_000);
    }

    @Test
    void 무료_배송은_상품_합계가_1만원_이상일_때만_적용된다() {
        Coupon coupon = aCoupon().freeShipping().build();

        assertThat(coupon.qualifiesFreeShipping(10_000)).isTrue();
        assertThat(coupon.qualifiesFreeShipping(9_999)).isFalse();
    }
}