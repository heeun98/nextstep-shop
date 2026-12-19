package nextstep.acceptance.support;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

/**
 * 인수 테스트에서 요일을 지정할 수 있는 시계. 기본값은 토요일이라
 * 요일을 지정하지 않은 시나리오에는 일요일 할인 1,000원이 끼지 않는다.
 */
public class TestClock extends Clock {

    public static final LocalDate 기본_날짜 = LocalDate.of(2026, 12, 19);   // 토요일

    private final ZoneId zone = ZoneId.systemDefault();
    private LocalDate 날짜 = 기본_날짜;

    public void 요일을_지정한다(DayOfWeek 요일) {
        날짜 = 기본_날짜.minusDays(기본_날짜.getDayOfWeek().getValue()).plusDays(요일.getValue());
    }

    public void 초기화한다() {
        날짜 = 기본_날짜;
    }

    @Override
    public ZoneId getZone() {
        return zone;
    }

    @Override
    public Clock withZone(ZoneId zone) {
        return Clock.fixed(instant(), zone);
    }

    @Override
    public Instant instant() {
        return 날짜.atStartOfDay(zone).toInstant();
    }
}