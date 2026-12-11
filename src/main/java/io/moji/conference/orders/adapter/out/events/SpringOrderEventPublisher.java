package io.moji.conference.orders.adapter.out.events;

import io.moji.conference.orders.api.events.OrderCancelled;
import io.moji.conference.orders.api.events.OrderConfirmed;
import io.moji.conference.orders.api.events.OrderExpired;
import io.moji.conference.orders.api.events.OrderPlaced;
import io.moji.conference.orders.api.events.PaymentRequested;
import io.moji.conference.orders.application.port.out.OrderEventPublisher;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

/**
 * Publishes to Spring's event bus inside the transaction. OrderEventsOutboxWriter listens
 * synchronously and writes the outbox row in that same transaction; Debezium takes it to Kafka.
 * Any other in-process listener still receives the event as before.
 */
@Component
public class SpringOrderEventPublisher implements OrderEventPublisher {

  private final ApplicationEventPublisher events;

  public SpringOrderEventPublisher(ApplicationEventPublisher events) {
    this.events = events;
  }

  @Override
  public void publish(OrderPlaced event) {
    events.publishEvent(event);
  }

  @Override
  public void publish(OrderCancelled event) {
    events.publishEvent(event);
  }

  @Override
  public void publish(OrderExpired event) {
    events.publishEvent(event);
  }

  @Override
  public void publish(PaymentRequested event) {
    events.publishEvent(event);
  }

  @Override
  public void publish(OrderConfirmed event) {
    events.publishEvent(event);
  }
}
