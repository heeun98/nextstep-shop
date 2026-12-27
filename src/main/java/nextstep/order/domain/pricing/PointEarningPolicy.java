package nextstep.order.domain.pricing;

import nextstep.member.domain.Grade;
import nextstep.member.domain.Point;
import org.springframework.stereotype.Component;

/**
 * 포인트 적립 정책. 적립 대상 금액(결제 금액 − 배송비)의 등급별 적립률만큼
 * 적립하며, 1포인트 미만은 버린다.
 */
@Component
public class PointEarningPolicy {

    public Point earned(Grade grade, int earnTarget) {
        return Point.of(Math.max(0, earnTarget) * ratePercent(grade) / 100);
    }

    private int ratePercent(Grade grade) {
        if (grade == Grade.VIP) {
            return 3;
        }
        if (grade == Grade.GOLD) {
            return 2;
        }
        return 1;
    }
}