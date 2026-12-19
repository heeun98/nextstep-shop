package nextstep.coupon.domain;

import nextstep.common.BusinessRuleException;
import org.junit.jupiter.api.Test;

import static nextstep.fixture.CouponBuilder.aCoupon;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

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

    @Test
    void 한도가_있는데_할인율이_100을_초과하면_만들_수_없다() {
        assertThatThrownBy(() -> new Coupon("OVER", CouponType.FIXED_RATE, 0, 101, 10_000))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("할인 한도 정률 쿠폰의 할인율은 1 이상 100 이하여야 합니다.");
    }

    @Test
    void 한도가_있는데_할인율이_1_미만이면_만들_수_없다() {
        assertThatThrownBy(() -> new Coupon("ZERO", CouponType.FIXED_RATE, 0, 0, 10_000))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("할인 한도 정률 쿠폰의 할인율은 1 이상 100 이하여야 합니다.");
    }

    @Test
    void 할인_한도가_1원_미만이면_만들_수_없다() {
        assertThatThrownBy(() -> new Coupon("NOCAP", CouponType.FIXED_RATE, 0, 20, 0))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("할인 한도는 1원 이상이어야 합니다.");
    }
}