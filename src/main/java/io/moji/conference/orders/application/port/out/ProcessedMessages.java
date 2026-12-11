package io.moji.conference.orders.application.port.out;

import java.util.UUID;

/** Inbox of the orders module. */
public interface ProcessedMessages {

  /** @return true the first time; false for a duplicate */
  boolean markProcessed(UUID messageId, String consumer);
}