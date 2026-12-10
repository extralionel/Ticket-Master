package io.moji.conference.notifications.application.exception;

/** The email couldn't be sent right now (timeout, provider down). Worth retrying. */
public class TransientNotificationFailure extends RuntimeException {
  public TransientNotificationFailure(String message) {
    super(message);
  }
}