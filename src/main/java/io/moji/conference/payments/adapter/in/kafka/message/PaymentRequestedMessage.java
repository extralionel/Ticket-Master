package io.moji.conference.payments.adapter.in.kafka.message;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.math.BigDecimal;
import java.util.UUID;

/** Our reading of "paymentRequested": only what payments needs (buyerId isn't used yet). */
@JsonIgnoreProperties(ignoreUnknown = true)
public record PaymentRequestedMessage(UUID orderId, BigDecimal amount, String currency, String cardToken) {

  @Override
  public String toString() {
    return "PaymentRequestedMessage[orderId=" + orderId + ", amount=" + amount + " " + currency
        + ", cardToken=***]";
  }
}