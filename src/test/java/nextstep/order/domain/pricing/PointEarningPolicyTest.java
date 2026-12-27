package nextstep.order.domain.pricing;

import nextstep.member.domain.Grade;
import nextstep.member.domain.Point;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PointEarningPolicyTest {

    private final PointEarningPolicy pointEarningPolicy = new PointEarningPolicy();

    @Test
    void 일반_회원은_적립_대상_금액의_1퍼센트를_적립한다() {
        assertThat(pointEarningPolicy.earned(Grade.NORMAL, 30_000)).isEqualTo(Point.of(300));
    }

    @Test
    void 적립_대상_금액이_0이면_적립_포인트도_0이다() {
        assertThat(pointEarningPolicy.earned(Grade.NORMAL, 0)).isEqualTo(Point.zero());
    }
}