package io.moji.conference.notifications.adapter.in.kafka.message;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/** Our reading of the "orderPlaced" contract: only what notifications needs. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record OrderPlacedMessage(UUID orderId, String buyerEmail, BigDecimal total,
                                 Instant reservedUntil) {
}