package io.moji.conference.orders.adapter.out.outbox;

import io.moji.conference.orders.api.events.OrderCancelled;
import io.moji.conference.orders.api.events.OrderConfirmed;
import io.moji.conference.orders.api.events.OrderExpired;
import io.moji.conference.orders.api.events.OrderPlaced;
import io.moji.conference.orders.api.events.PaymentRequested;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;
import org.springframework.context.event.EventListener;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

/**
 * Turns the orders integration events into outbox rows.
 *
 * <p>A plain {@code @EventListener} runs SYNCHRONOUSLY, in the publisher's thread and inside its
 * transaction: the row commits or rolls back together with the order. That is the whole point of
 * the outbox. {@code MANDATORY} makes it explicit: publishing one of these events outside a
 * transaction is a bug and fails loudly instead of writing a row nobody guarantees.
 *
 * <p>The application layer doesn't know the outbox exists: it still calls
 * {@code OrderEventPublisher}. Swapping Modulith externalization for Debezium only touched adapters.
 */
@Component
public class OrderEventsOutboxWriter {

  /** Router: aggregatetype 'orders' → topic ticketflow.orders.v1 */
  private static final String AGGREGATE_TYPE = "orders";

  private final JdbcClient jdbc;
  private final JsonMapper json;

  public OrderEventsOutboxWriter(JdbcClient jdbc, JsonMapper json) {
    this.jdbc = jdbc;
    this.json = json;
  }

  @EventListener
  @Transactional(propagation = Propagation.MANDATORY)
  public void on(OrderPlaced event) {
    write(event.orderId(), "orderPlaced", event, event.occurredAt());
  }

  @EventListener
  @Transactional(propagation = Propagation.MANDATORY)
  public void on(OrderCancelled event) {
    write(event.orderId(), "orderCancelled", event, event.occurredAt());
  }

  @EventListener
  @Transactional(propagation = Propagation.MANDATORY)
  public void on(OrderExpired event) {
    write(event.orderId(), "orderExpired", event, event.occurredAt());
  }

  @EventListener
  @Transactional(propagation = Propagation.MANDATORY)
  public void on(PaymentRequested event) {
    write(event.orderId(), "paymentRequested", event, event.occurredAt());
  }

  @EventListener
  @Transactional(propagation = Propagation.MANDATORY)
  public void on(OrderConfirmed event) {
    write(event.orderId(), "orderConfirmed", event, event.occurredAt());
  }

  private void write(UUID orderId, String type, Object event, Instant occurredAt) {
    jdbc.sql("""
            INSERT INTO outbox (id, aggregatetype, aggregateid, type, payload, occurred_at)
            VALUES (:id, :aggregateType, :aggregateId, :type, CAST(:payload AS jsonb), :occurredAt)
            """)
        .param("id", UUID.randomUUID())
        .param("aggregateType", AGGREGATE_TYPE)
        .param("aggregateId", orderId.toString())
        .param("type", type)
        // Same JSON the Spring Kafka serializer produced in 5.1 (Jackson 3, ISO-8601 dates):
        // consumers can't tell the difference
        .param("payload", json.writeValueAsString(event))
        // The Postgres driver binds OffsetDateTime to timestamptz; Instant isn't supported directly
        .param("occurredAt", occurredAt.atOffset(ZoneOffset.UTC))
        .update();
  }
}