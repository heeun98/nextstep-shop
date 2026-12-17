package nextstep.domain.order;

import org.junit.jupiter.api.Test;

import static nextstep.fixture.CouponBuilder.aCoupon;
import static org.assertj.core.api.Assertions.assertThat;

class OrderCouponTest {

    @Test
    void 정액_쿠폰은_금액을_그대로_뺀다() {
        OrderCoupon coupon = aCoupon().fixedAmount(5_000).buildForOrder();

        assertThat(coupon.applyDiscount(30_000)).isEqualTo(25_000);
    }

    @Test
    void 정률_쿠폰은_비율만큼_할인한다() {
        OrderCoupon coupon = aCoupon().rate(10).buildForOrder();

        assertThat(coupon.applyDiscount(30_000)).isEqualTo(27_000);
    }

    @Test
    void 무료_배송_쿠폰은_금액을_바꾸지_않는다() {
        OrderCoupon coupon = aCoupon().freeShipping().buildForOrder();

        assertThat(coupon.applyDiscount(30_000)).isEqualTo(30_000);
    }
}
