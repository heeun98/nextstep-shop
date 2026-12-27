package nextstep.order.domain.pricing;

import nextstep.order.domain.Money;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;

import static org.assertj.core.api.Assertions.assertThat;

class SundayDiscountPolicyTest {

    private final SundayDiscountPolicy sundayDiscountPolicy = new SundayDiscountPolicy();

    @Test
    void 일요일에는_1000원을_할인한다() {
        assertThat(sundayDiscountPolicy.discount(dateOn(DayOfWeek.SUNDAY))).isEqualTo(new Money(1_000));
    }

    @Test
    void 일요일이_아니면_할인이_없다() {
        assertThat(sundayDiscountPolicy.discount(dateOn(DayOfWeek.MONDAY))).isEqualTo(Money.ZERO);
        assertThat(sundayDiscountPolicy.discount(dateOn(DayOfWeek.SATURDAY))).isEqualTo(Money.ZERO);
    }

    /** 원하는 요일의 날짜를 만든다. 날짜 자체는 의미 없다. */
    private static LocalDate dateOn(DayOfWeek dayOfWeek) {
        return LocalDate.of(2026, 1, 1).with(TemporalAdjusters.nextOrSame(dayOfWeek));
    }
}
