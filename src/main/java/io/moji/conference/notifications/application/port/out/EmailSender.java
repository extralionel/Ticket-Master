package io.moji.conference.notifications.application.port.out;

public interface EmailSender {
  void send(String to, String subject, String body);
}