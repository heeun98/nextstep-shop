package nextstep.order.domain.pricing;

import nextstep.member.domain.Grade;
import org.springframework.stereotype.Component;

/** 회원 등급에 따른 주문 금액 할인 정책. VIP 10%, GOLD 5%. */
@Component
public class GradeDiscountPolicy {

    public int apply(Grade grade, int amount) {
        if (grade == Grade.VIP) return (int) (amount * 0.9);
        if (grade == Grade.GOLD) return (int) (amount * 0.95);
        return amount;
    }
}