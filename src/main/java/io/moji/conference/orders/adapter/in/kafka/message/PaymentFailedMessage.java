package io.moji.conference.orders.adapter.in.kafka.message;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
public record PaymentFailedMessage(UUID orderId, String reason) {
}