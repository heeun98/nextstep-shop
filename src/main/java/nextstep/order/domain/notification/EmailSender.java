package nextstep.order.domain.notification;

/** 이메일 발송 포트. 구현은 infrastructure가 담당한다. */
public interface EmailSender {

    void send(String to, String content);
}