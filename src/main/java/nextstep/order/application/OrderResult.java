package nextstep.order.application;

/** 주문 유스케이스의 출력. 결제 금액과 포인트 적립 결과를 담는다. */
public record OrderResult(int total, int usedPoints, int earnedPoints) {
}