package io.moji.conference.notifications.application.port.out;

import java.util.UUID;

/** Inbox port: remembers which messages a consumer has already handled. */
public interface ProcessedMessages {

  /**
   * Records the message as processed by this consumer.
   *
   * @return true the first time; false if it was already recorded (a duplicate)
   */
  boolean markProcessed(UUID messageId, String consumer);

}
