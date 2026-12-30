package nextstep.order.domain.pricing;

import nextstep.member.domain.Point;
import nextstep.order.domain.Money;

/**
 * 포인트 정산이 끝난 결제 내역 — 차감 포인트, 최종 결제 금액,
 * 포인트 적립 대상(결제 금액 − 배송비)을 주문 시점의 값으로 보존한다.
 */
public record Payment(Point usedPoints, Money total, Money earnTarget) {
}