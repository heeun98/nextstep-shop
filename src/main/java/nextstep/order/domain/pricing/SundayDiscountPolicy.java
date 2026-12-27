package nextstep.order.domain.pricing;

import nextstep.order.domain.Money;
import org.springframework.stereotype.Component;

import java.time.DayOfWeek;
import java.time.LocalDate;

/** 주문 날짜에 따른 할인 정책. 일요일 주문은 1,000원을 추가로 할인한다. */
@Component
public class SundayDiscountPolicy {

    public Money discount(LocalDate orderDate) {
        if (orderDate.getDayOfWeek() == DayOfWeek.SUNDAY) {
            return new Money(1000);
        }
        return Money.ZERO;
    }
}
