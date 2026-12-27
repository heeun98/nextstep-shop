package nextstep.order.domain.pricing;

import nextstep.common.BusinessRuleException;
import nextstep.member.domain.Point;
import nextstep.order.domain.Money;

/**
 * 사용 포인트 — 주문 요청에서 회원이 쓰겠다고 지정한 포인트.
 * 100포인트 단위가 아닌 요청은 존재할 수 없다(생성 시 거부).
 * 실제로 차감되는 양(차감 포인트)과는 다른 개념이다.
 */
public class UsePoints {

    private final int value;

    public UsePoints(int value) {
        if (value % 100 != 0) {
            throw new BusinessRuleException("포인트는 100포인트 단위로 사용할 수 있습니다.");
        }
        this.value = value;
    }

    /** 포인트를 쓰지 않는 주문. */
    public static UsePoints none() {
        return new UsePoints(0);
    }

    /** 차감 포인트 — 사용 포인트와 포인트 적용 전 금액 중 작은 쪽. */
    public Point deductedPoints(Money totalBeforePoints) {
        return new Money(value).min(totalBeforePoints).toPoint();
    }
}
