package nextstep.order.domain.pricing;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PointUsagePolicyTest {

    private final PointUsagePolicy pointUsagePolicy = new PointUsagePolicy();

    @Test
    void 사용_포인트가_포인트_적용_전_금액_이하면_그대로_차감한다() {
        assertThat(pointUsagePolicy.usedPoints(5_000, 57_000)).isEqualTo(5_000);
    }

    @Test
    void 사용_포인트가_포인트_적용_전_금액을_초과하면_그_금액까지만_차감한다() {
        assertThat(pointUsagePolicy.usedPoints(10_000, 9_000)).isEqualTo(9_000);
    }
}
