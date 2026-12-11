package io.moji.conference.shared.kafka;

import static java.nio.charset.StandardCharsets.UTF_8;

import java.util.Map;
import java.util.UUID;
import org.springframework.kafka.support.KafkaHeaders;

/** The id a consumer deduplicates with (inbox). */
public final class MessageIds {

  /** Set by Debezium from the outbox id. NOT "id": Spring Messaging reserves that name */
  private static final String MESSAGE_ID = "messageId";

  private MessageIds() {
  }

  /**
   * The outbox id if the message has one; otherwise a stable id from the record's coordinates,
   * which still deduplicates redeliveries of the SAME record.
   */
  public static UUID from(Map<String, Object> headers) {
    String value = switch (headers.get(MESSAGE_ID)) {
      case null -> null;
      case byte[] bytes -> new String(bytes, UTF_8);
      case String text -> text;
      case Object other -> other.toString();
    };
    if (value != null) {
      return UUID.fromString(value);
    }
    String coordinates = headers.get(KafkaHeaders.RECEIVED_TOPIC) + "-"
        + headers.get(KafkaHeaders.RECEIVED_PARTITION) + "@" + headers.get(KafkaHeaders.OFFSET);
    return UUID.nameUUIDFromBytes(coordinates.getBytes(UTF_8));
  }
}