package nextstep.acceptance.steps;

import io.cucumber.java.en.Given;
import nextstep.acceptance.support.TestClock;

import java.time.DayOfWeek;
import java.util.Map;

public class TimeSteps {

    private static final Map<String, DayOfWeek> 요일 = Map.of(
            "월요일", DayOfWeek.MONDAY,
            "화요일", DayOfWeek.TUESDAY,
            "수요일", DayOfWeek.WEDNESDAY,
            "목요일", DayOfWeek.THURSDAY,
            "금요일", DayOfWeek.FRIDAY,
            "토요일", DayOfWeek.SATURDAY,
            "일요일", DayOfWeek.SUNDAY
    );

    private final TestClock clock;

    public TimeSteps(TestClock clock) {
        this.clock = clock;
    }

    @Given("오늘은 {string}이다")
    public void 오늘은(String 요일_이름) {
        DayOfWeek 지정_요일 = 요일.get(요일_이름);
        if (지정_요일 == null) {
            throw new IllegalArgumentException("알 수 없는 요일: " + 요일_이름);
        }
        clock.요일을_지정한다(지정_요일);
    }
}