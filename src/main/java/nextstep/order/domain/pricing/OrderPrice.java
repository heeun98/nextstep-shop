package nextstep.order.domain.pricing;

import nextstep.member.domain.Point;
import nextstep.order.domain.Money;

/**
 * 주문 금액 계산 결과. 결제 금액과 그 안에 포함된 배송비를 함께 보존해,
 * 두 값이 항상 같은 계산에서 나왔음을 보장한다.
 */
public record OrderPrice(Money paymentTotal, Money shippingFee) {

    /** 사용 포인트를 정산한 결제 내역 — 차감 포인트, 최종 결제 금액, 적립 대상. */
    public Payment settle(UsePoints usePoints) {
        Point usedPoints = usePoints.deductedPoints(paymentTotal);
        Money total = paymentTotal.discount(usedPoints);
        return new Payment(usedPoints, total, total.discount(shippingFee));
    }
}