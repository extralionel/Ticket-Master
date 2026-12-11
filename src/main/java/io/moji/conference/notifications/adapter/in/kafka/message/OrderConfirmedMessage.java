package io.moji.conference.notifications.adapter.in.kafka.message;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
public record OrderConfirmedMessage(UUID orderId, String buyerEmail, String paymentReference) {
}