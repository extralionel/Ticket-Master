package io.moji.conference.payments.adapter.out.outbox;

import io.moji.conference.payments.application.port.out.PaymentEvents;
import io.moji.conference.payments.domain.ChargeResult.Approved;
import io.moji.conference.payments.domain.ChargeResult.Declined;
import io.moji.conference.payments.domain.Payment;
import java.time.ZoneOffset;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

/**
 * Writes the charge result to payments_outbox. Debezium routes aggregatetype 'payments' to
 * ticketflow.payments.v1. Key = orderId: every message about one order stays in order,
 * across both topics' partitions logic.
 */
@Component
public class PaymentsOutboxWriter implements PaymentEvents {

  private static final String AGGREGATE_TYPE = "payments";

  private final JdbcClient jdbc;
  private final JsonMapper json;

  public PaymentsOutboxWriter(JdbcClient jdbc, JsonMapper json) {
    this.jdbc = jdbc;
    this.json = json;
  }

  @Override
  @Transactional(propagation = Propagation.MANDATORY)
  public void paymentCompleted(Payment payment) {
    switch (payment.result()) {
      case Approved a -> write(payment, "paymentSucceeded", new PaymentSucceeded(payment.id(),
          payment.orderId(), a.reference(), payment.amount(), payment.currency(),
          payment.createdAt()));
      case Declined d -> write(payment, "paymentFailed", new PaymentFailed(payment.id(),
          payment.orderId(), d.reason(), payment.createdAt()));
    }
  }

  private void write(Payment payment, String type, Object message) {
    jdbc.sql("""
            INSERT INTO payments_outbox (id, aggregatetype, aggregateid, type, payload, occurred_at)
            VALUES (:id, :aggregateType, :aggregateId, :type, CAST(:payload AS jsonb), :occurredAt)
            """)
        .param("id", UUID.randomUUID())
        .param("aggregateType", AGGREGATE_TYPE)
        .param("aggregateId", payment.orderId().toString())
        .param("type", type)
        .param("payload", json.writeValueAsString(message))
        .param("occurredAt", payment.createdAt().atOffset(ZoneOffset.UTC))
        .update();
  }
}