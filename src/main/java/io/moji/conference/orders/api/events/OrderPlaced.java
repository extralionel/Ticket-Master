package io.moji.conference.orders.api.events;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.springframework.modulith.events.Externalized;

/**
 * Integration event: a PUBLIC contract on ticketflow.orders.v1. It carries what a consumer
 * needs without calling us back (event-carried state transfer). Only add fields: renaming or
 * removing one breaks consumers we may not even know about.
 *
 * <p>Reaches Kafka through the transactional outbox + Debezium (task 5.2), not @Externalized.
 */
public record OrderPlaced(
    UUID orderId,
    UUID eventId,
    String buyerEmail,
    BigDecimal total,
    Instant reservedUntil,
    Instant occurredAt) {
}