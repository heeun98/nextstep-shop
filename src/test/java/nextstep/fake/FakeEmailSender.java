package nextstep.fake;

import nextstep.order.domain.notification.EmailSender;

import java.util.ArrayList;
import java.util.List;

/** 실제 발송 대신 요청을 기록만 한다. */
public class FakeEmailSender implements EmailSender {

    public record SendRequest(String to, String content) {
    }

    private final List<SendRequest> sendRequests = new ArrayList<>();

    @Override
    public void send(String to, String content) {
        sendRequests.add(new SendRequest(to, content));
    }

    public List<SendRequest> sendRequests() {
        return sendRequests;
    }
}