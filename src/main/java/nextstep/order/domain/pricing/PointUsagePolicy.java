package nextstep.order.domain.pricing;

import org.springframework.stereotype.Component;

/**
 * 포인트 사용(차감) 정책. 포인트는 계산 순서 마지막에 적용하며,
 * 사용 포인트가 포인트 적용 전 금액을 초과하면 그 금액까지만 차감한다.
 */
@Component
public class PointUsagePolicy {

    public int usedPoints(int requested, int totalBeforePoints) {
        return Math.min(requested, totalBeforePoints);
    }
}
