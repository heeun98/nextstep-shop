package nextstep.order.domain.pricing;

import nextstep.member.domain.Grade;
import nextstep.member.domain.Point;
import nextstep.order.domain.Money;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PointEarningPolicyTest {

    private final PointEarningPolicy pointEarningPolicy = new PointEarningPolicy();

    @Test
    void 일반_회원은_적립_대상_금액의_1퍼센트를_적립한다() {
        assertThat(pointEarningPolicy.earned(Grade.NORMAL, new Money(30_000))).isEqualTo(new Point(300));
    }

    @Test
    void 골드_회원은_적립_대상_금액의_2퍼센트를_적립하고_1포인트_미만은_버린다() {
        // 57,095 × 2% = 1,141.9 → 1,141
        assertThat(pointEarningPolicy.earned(Grade.GOLD, new Money(57_095))).isEqualTo(new Point(1_141));
    }

    @Test
    void VIP_회원은_적립_대상_금액의_3퍼센트를_적립한다() {
        assertThat(pointEarningPolicy.earned(Grade.VIP, new Money(15_000))).isEqualTo(new Point(450));
    }

    @Test
    void 적립_대상_금액이_0이면_적립_포인트도_0이다() {
        assertThat(pointEarningPolicy.earned(Grade.NORMAL, Money.ZERO)).isEqualTo(Point.zero());
    }
}