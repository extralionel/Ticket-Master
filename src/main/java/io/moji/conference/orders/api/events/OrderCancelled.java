package io.moji.conference.orders.api.events;

import java.time.Instant;
import java.util.UUID;
import org.springframework.modulith.events.Externalized;

public record OrderCancelled(
    UUID orderId,
    UUID eventId,
    String buyerEmail,
    String reason,
    Instant occurredAt) {
}