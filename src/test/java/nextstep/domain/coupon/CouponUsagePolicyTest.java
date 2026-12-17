package nextstep.domain.coupon;

import nextstep.domain.common.BusinessRuleException;
import nextstep.domain.member.Grade;
import org.junit.jupiter.api.Test;

import static nextstep.fixture.CouponBuilder.aCoupon;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** 쿠폰 사용 조건 테스트. 주문 흐름을 거치지 않고 자격 판정만 격리해 검증한다. */
class CouponUsagePolicyTest {

    private final CouponUsagePolicy couponUsagePolicy = new CouponUsagePolicy();

    @Test
    void VIP는_무료_배송_쿠폰을_사용할_수_없다() {
        assertThatThrownBy(() -> couponUsagePolicy.validate(Grade.VIP, aCoupon().freeShipping().build()))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("VIP 회원은 무료 배송 쿠폰을 사용할 수 없습니다.");
    }

    @Test
    void VIP가_아니면_무료_배송_쿠폰을_사용할_수_있다() {
        assertThatCode(() -> couponUsagePolicy.validate(Grade.NORMAL, aCoupon().freeShipping().build()))
                .doesNotThrowAnyException();
    }

    @Test
    void VIP도_할인_쿠폰은_사용할_수_있다() {
        assertThatCode(() -> couponUsagePolicy.validate(Grade.VIP, aCoupon().fixedAmount(5_000).build()))
                .doesNotThrowAnyException();
    }
}