package io.moji.conference.orders.adapter.in.kafka.message;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.UUID;

/** Our reading of the "paymentSucceeded" contract: only what orders needs. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record PaymentSucceededMessage(UUID orderId, String reference) {

}