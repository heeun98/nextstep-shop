package nextstep.order.domain.pricing;

import nextstep.order.domain.Money;

/**
 * 주문 금액 계산 결과. 결제 금액과 그 안에 포함된 배송비를 함께 보존해,
 * 두 값이 항상 같은 계산에서 나왔음을 보장한다.
 */
public record OrderPrice(Money paymentTotal, Money shippingFee) {

    /** 포인트 적립 대상 — 실제 결제한 금액에서 배송비를 뺀 금액. */
    public Money earnTargetOf(Money paidTotal) {
        return paidTotal.discount(shippingFee);
    }
}