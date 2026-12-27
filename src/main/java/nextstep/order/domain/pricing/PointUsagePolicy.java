package nextstep.order.domain.pricing;

import nextstep.common.BusinessRuleException;
import nextstep.order.domain.Money;
import org.springframework.stereotype.Component;

/**
 * 포인트 사용(차감) 정책. 사용 포인트는 100포인트 단위여야 하고(0은 쓰지 않는
 * 주문), 포인트는 계산 순서 마지막에 적용하며, 사용 포인트가 포인트 적용 전
 * 금액을 초과하면 그 금액까지만 차감한다.
 */
@Component
public class PointUsagePolicy {

    public Money usedPoints(int requested, Money totalBeforePoints) {
        if (requested % 100 != 0) {
            throw new BusinessRuleException("포인트는 100포인트 단위로 사용할 수 있습니다.");
        }
        return Money.of(requested).min(totalBeforePoints);
    }
}
