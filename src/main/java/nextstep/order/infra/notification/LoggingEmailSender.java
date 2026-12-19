package nextstep.order.infra.notification;

import lombok.extern.slf4j.Slf4j;
import nextstep.order.domain.notification.EmailSender;
import org.springframework.stereotype.Component;

/** 이메일 발송. 실제 발송 대신 로그만 남긴다. */
@Slf4j
@Component
public class LoggingEmailSender implements EmailSender {

    @Override
    public void send(String to, String content) {
        log.info("[이메일] 받는사람={}, 내용={}", to, content);
    }
}
