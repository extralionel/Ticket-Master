package io.moji.conference.notifications.application.exception;

/**
 * The email will never be sent, however often we retry (invalid address, recipient blocked).
 * The error handler sends it straight to the DLT.
 */
public class PermanentNotificationFailure extends RuntimeException {
  public PermanentNotificationFailure(String message) {
    super(message);
  }
}