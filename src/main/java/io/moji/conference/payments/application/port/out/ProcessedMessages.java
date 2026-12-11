package io.moji.conference.payments.application.port.out;

import java.util.UUID;

public interface ProcessedMessages {
  boolean markProcessed(UUID messageId, String consumer);
}