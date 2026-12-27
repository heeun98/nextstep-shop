package nextstep.order.domain.pricing;

import nextstep.member.domain.Grade;
import nextstep.order.domain.Money;
import org.springframework.stereotype.Component;

/** 회원 등급에 따른 주문 금액 할인 정책. VIP 10%, GOLD 5%. 원 단위 미만 버림. */
@Component
public class GradeDiscountPolicy {

    public Money apply(Grade grade, Money amount) {
        if (grade == Grade.VIP) return amount.percent(90);
        if (grade == Grade.GOLD) return amount.percent(95);
        return amount;
    }
}