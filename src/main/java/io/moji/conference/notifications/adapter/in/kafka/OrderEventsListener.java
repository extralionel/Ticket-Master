package io.moji.conference.notifications.adapter.in.kafka;

import io.moji.conference.notifications.adapter.in.kafka.message.OrderCancelledMessage;
import io.moji.conference.notifications.adapter.in.kafka.message.OrderConfirmedMessage;
import io.moji.conference.notifications.adapter.in.kafka.message.OrderExpiredMessage;
import io.moji.conference.notifications.adapter.in.kafka.message.OrderPlacedMessage;
import io.moji.conference.notifications.application.service.OrderNotifier;
import io.moji.conference.shared.kafka.MessageIds;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Headers;
import org.springframework.stereotype.Component;


/**
 * Inbound adapter fed by Kafka. Each @KafkaHandler receives one message type (type header +
 * our type mapping). Failures are handled by the notifications container factory: blocking
 * retries, then ticketflow.orders.v1.dlt.
 */
@Slf4j
@Component
@KafkaListener(topics = "ticketflow.orders.v1", groupId = "ticketflow-notifications")
public class OrderEventsListener {

  /** Set by Debezium from outbox.id. NOT "id": Spring Messaging reserves that header name */
  private static final String MESSAGE_ID = "messageId";

  private final OrderNotifier notifier;

  public OrderEventsListener(OrderNotifier notifier) {
    this.notifier = notifier;
  }

  @KafkaHandler
  void on(OrderPlacedMessage message, @Headers Map<String, Object> headers) {
    notifier.orderReserved(MessageIds.from(headers),  message.orderId(),
        message.buyerEmail(), message.total(), message.reservedUntil());
  }

  @KafkaHandler
  void on(OrderCancelledMessage message,  @Headers Map<String, Object> headers) {
    notifier.orderCancelled(MessageIds.from(headers),
        message.orderId(), message.buyerEmail(), message.reason());
  }

  @KafkaHandler
  void on(OrderExpiredMessage message,  @Headers Map<String, Object> headers) {
    notifier.orderExpired(MessageIds.from(headers), message.orderId(),
        message.buyerEmail());
  }

  @KafkaHandler
  void on(OrderConfirmedMessage message, @Headers Map<String, Object> headers) {
    notifier.orderConfirmed(MessageIds.from(headers), message.orderId(), message.buyerEmail(),
        message.paymentReference());
  }

  /**
   * The outbox id, if present. Messages published before task 5.2's header change don't have
   * it: for those we derive a stable id from the record's coordinates. That still deduplicates
   * redeliveries of THE SAME record (rebalance, offset reset), but not a resend by Debezium
   * (that's a new record, with a new offset).
   */

  /*
  private static UUID messageId(Map<String, Object> headers, String type) {
    // Unknown headers usually arrive as raw bytes; handle String too in case a mapper converts
    String value = switch (headers.get(MESSAGE_ID)) {
      case null -> null;
      case byte[] bytes -> new String(bytes, UTF_8);
      case String text -> text;
      case Object other -> other.toString();
    };
    String coordinates = headers.get(KafkaHeaders.RECEIVED_TOPIC) + "-"
        + headers.get(KafkaHeaders.RECEIVED_PARTITION) + "@" + headers.get(KafkaHeaders.OFFSET);
    // The thread name in the log line shows which of the 3 consumer threads got the partition
    log.info("Received {} {} (messageId={})", type, coordinates, value);
    return value != null
        ? UUID.fromString(value)
        : UUID.nameUUIDFromBytes(coordinates.getBytes(UTF_8));
  }*/
}
