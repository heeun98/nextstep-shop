package nextstep.fake;

import nextstep.order.domain.payment.PaymentClient;

import java.util.ArrayList;
import java.util.List;

/** 실제 결제 대신 요청을 기록만 한다. */
public class FakePaymentClient implements PaymentClient {

    public record PayRequest(String cardNo, int amount) {
    }

    private final List<PayRequest> payRequests = new ArrayList<>();

    @Override
    public void pay(String cardNo, int amount) {
        payRequests.add(new PayRequest(cardNo, amount));
    }

    public List<PayRequest> payRequests() {
        return payRequests;
    }
}