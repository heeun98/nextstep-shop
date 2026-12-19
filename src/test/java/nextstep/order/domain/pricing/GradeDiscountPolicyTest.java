package nextstep.order.domain.pricing;

import nextstep.member.domain.Grade;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class GradeDiscountPolicyTest {

    private final GradeDiscountPolicy policy = new GradeDiscountPolicy();

    @Test
    void VIP는_10퍼센트_할인된다() {
        assertThat(policy.apply(Grade.VIP, 10_000)).isEqualTo(9_000);
    }

    @Test
    void 골드는_5퍼센트_할인된다() {
        assertThat(policy.apply(Grade.GOLD, 10_000)).isEqualTo(9_500);
    }

    @Test
    void 일반은_할인되지_않는다() {
        assertThat(policy.apply(Grade.NORMAL, 10_000)).isEqualTo(10_000);
    }
}