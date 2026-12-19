package nextstep.order.domain.payment;

/** 결제 포트. 구현은 infrastructure가 담당한다. */
public interface PaymentClient {

    void pay(String cardNo, int amount);
}