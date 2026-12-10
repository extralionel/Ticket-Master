package io.moji.conference.notifications.adapter.in.kafka;

import io.moji.conference.notifications.adapter.in.kafka.message.OrderCancelledMessage;
import io.moji.conference.notifications.adapter.in.kafka.message.OrderExpiredMessage;
import io.moji.conference.notifications.adapter.in.kafka.message.OrderPlacedMessage;
import io.moji.conference.notifications.application.service.OrderNotifier;
import org.springframework.kafka.annotation.KafkaHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Inbound adapter, like a controller, but fed by Kafka. One listener for the topic; each
 * @KafkaHandler receives one message type (chosen by the type header + our type mapping).
 * groupId: notifications has its own position (offset) in the topic, independent of any
 * other consumer group that reads the same messages.
 * Types we don't map (catalogue's, future ones) fail to deserialize: the
 * ErrorHandlingDeserializer hands them to the error handler, which logs and skips them.
 * Task 5.3 sends them to a Dead Letter Topic instead.
 */
@Component
@KafkaListener(topics = "ticketflow.orders.v1", groupId = "ticketflow-notifications")
public class OrderEventsListener {

  private final OrderNotifier notifier;

  public OrderEventsListener(OrderNotifier notifier) {
    this.notifier = notifier;
  }

  @KafkaHandler
  void on(OrderPlacedMessage message) {
    notifier.orderReserved(message.orderId(), message.buyerEmail(), message.total(),
        message.reservedUntil());
  }

  @KafkaHandler
  void on(OrderCancelledMessage message) {
    notifier.orderCancelled(message.orderId(), message.buyerEmail(), message.reason());
  }

  @KafkaHandler
  void on(OrderExpiredMessage message) {
    notifier.orderExpired(message.orderId(), message.buyerEmail());
  }
}
