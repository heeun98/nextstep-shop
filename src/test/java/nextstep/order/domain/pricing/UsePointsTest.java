package nextstep.order.domain.pricing;

import nextstep.common.BusinessRuleException;
import nextstep.member.domain.Point;
import nextstep.order.domain.Money;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class UsePointsTest {

    @Test
    void 사용_포인트가_100포인트_단위가_아니면_거부한다() {
        assertThatThrownBy(() -> new UsePoints(150))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("포인트는 100포인트 단위로 사용할 수 있습니다.");
    }

    @Test
    void 차감_포인트는_사용_포인트가_포인트_적용_전_금액_이하면_그대로다() {
        assertThat(new UsePoints(5_000).deductedPoints(new Money(57_000))).isEqualTo(new Point(5_000));
    }

    @Test
    void 차감_포인트는_사용_포인트가_포인트_적용_전_금액을_초과하면_그_금액까지다() {
        assertThat(new UsePoints(10_000).deductedPoints(new Money(9_000))).isEqualTo(new Point(9_000));
    }

    @Test
    void 사용_포인트_0은_포인트를_쓰지_않는_주문이다() {
        assertThat(UsePoints.none().deductedPoints(new Money(13_000))).isEqualTo(Point.zero());
    }
}
