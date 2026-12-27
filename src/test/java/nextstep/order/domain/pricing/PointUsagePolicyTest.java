package nextstep.order.domain.pricing;

import nextstep.common.BusinessRuleException;
import nextstep.member.domain.Point;
import nextstep.order.domain.Money;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PointUsagePolicyTest {

    private final PointUsagePolicy pointUsagePolicy = new PointUsagePolicy();

    @Test
    void 사용_포인트가_포인트_적용_전_금액_이하면_그대로_차감한다() {
        assertThat(pointUsagePolicy.usedPoints(5_000, Money.of(57_000))).isEqualTo(Point.of(5_000));
    }

    @Test
    void 사용_포인트가_포인트_적용_전_금액을_초과하면_그_금액까지만_차감한다() {
        assertThat(pointUsagePolicy.usedPoints(10_000, Money.of(9_000))).isEqualTo(Point.of(9_000));
    }

    @Test
    void 사용_포인트가_100포인트_단위가_아니면_거부한다() {
        assertThatThrownBy(() -> pointUsagePolicy.usedPoints(150, Money.of(13_000)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("포인트는 100포인트 단위로 사용할 수 있습니다.");
    }

    @Test
    void 사용_포인트_0은_포인트를_쓰지_않는_주문이다() {
        assertThat(pointUsagePolicy.usedPoints(0, Money.of(13_000))).isEqualTo(Point.zero());
    }
}
