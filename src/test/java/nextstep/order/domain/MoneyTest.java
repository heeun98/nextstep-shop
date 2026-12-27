package nextstep.order.domain;

import nextstep.member.domain.Point;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MoneyTest {

    @Test
    void 금액은_0원_미만이_될_수_없다() {
        assertThatThrownBy(() -> Money.of(-1))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void 금액을_더하면_합한_금액이_된다() {
        assertThat(Money.of(49_400).plus(Money.of(3_000))).isEqualTo(Money.of(52_400));
    }

    @Test
    void 하한_차감은_뺀_금액이_되_0원_미만이_되지_않는다() {
        assertThat(Money.of(3_000).minusToZero(Money.of(1_000))).isEqualTo(Money.of(2_000));
        assertThat(Money.of(500).minusToZero(Money.of(1_000))).isEqualTo(Money.ZERO);
    }

    @Test
    void 포인트로_낸_만큼_차감한다_1포인트는_1원이다() {
        assertThat(Money.of(57_000).minusToZero(Point.of(5_000))).isEqualTo(Money.of(52_000));
    }

    @Test
    void 퍼센트_계산은_원_단위_미만을_버린다() {
        // 60,100의 95% = 57,095 / 57,095의 2% = 1,141.9 → 1,141
        assertThat(Money.of(60_100).percent(95)).isEqualTo(Money.of(57_095));
        assertThat(Money.of(57_095).percent(2)).isEqualTo(Money.of(1_141));
    }

    @Test
    void 두_금액_중_작은_쪽을_고른다() {
        assertThat(Money.of(10_000).min(Money.of(9_000))).isEqualTo(Money.of(9_000));
        assertThat(Money.of(9_000).min(Money.of(9_000))).isEqualTo(Money.of(9_000));
    }

    @Test
    void 기준_금액_이상인지_판정한다() {
        assertThat(Money.of(50_000).isAtLeast(Money.of(50_000))).isTrue();
        assertThat(Money.of(49_999).isAtLeast(Money.of(50_000))).isFalse();
    }
}