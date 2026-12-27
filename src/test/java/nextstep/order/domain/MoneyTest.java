package nextstep.order.domain;

import nextstep.member.domain.Point;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MoneyTest {

    @Test
    void 금액은_0원_미만이_될_수_없다() {
        assertThatThrownBy(() -> new Money(-1))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void 금액을_더하면_합한_금액이_된다() {
        assertThat(new Money(49_400).plus(new Money(3_000))).isEqualTo(new Money(52_400));
    }

    @Test
    void 할인은_뺀_금액이_되고_0원_미만으로_내려가지_않는다() {
        assertThat(new Money(3_000).discount(new Money(1_000))).isEqualTo(new Money(2_000));
        assertThat(new Money(500).discount(new Money(1_000))).isEqualTo(Money.ZERO);
    }

    @Test
    void 포인트로_낸_만큼_할인한다_1포인트는_1원이다() {
        assertThat(new Money(57_000).discount(new Point(5_000))).isEqualTo(new Money(52_000));
    }

    @Test
    void 퍼센트_계산은_원_단위_미만을_버린다() {
        // 60,100의 95% = 57,095 / 57,095의 2% = 1,141.9 → 1,141
        assertThat(new Money(60_100).percent(95)).isEqualTo(new Money(57_095));
        assertThat(new Money(57_095).percent(2)).isEqualTo(new Money(1_141));
    }

    @Test
    void 두_금액_중_작은_쪽을_고른다() {
        assertThat(new Money(10_000).min(new Money(9_000))).isEqualTo(new Money(9_000));
        assertThat(new Money(9_000).min(new Money(9_000))).isEqualTo(new Money(9_000));
    }

    @Test
    void 기준_금액_이상인지_판정한다() {
        assertThat(new Money(50_000).isAtLeast(new Money(50_000))).isTrue();
        assertThat(new Money(49_999).isAtLeast(new Money(50_000))).isFalse();
    }
}