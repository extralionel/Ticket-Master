package io.moji.conference.notifications.adapter.out.email;

import io.moji.conference.notifications.application.port.out.EmailSender;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class LoggingEmailSender implements EmailSender {

  @Override
  public void send(String to, String subject, String body) {
    log.info("EMAIL to={} subject=\"{}\" body=\"{}\"", to, subject, body);
  }
}
