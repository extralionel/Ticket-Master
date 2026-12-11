package io.moji.conference.payments.application.port.in.command;

import java.math.BigDecimal;
import java.util.UUID;

public record ChargePaymentCommand(UUID messageId, UUID orderId, BigDecimal amount,
   String currency, String cardToken) {

  /** Never print the token */
  @Override
  public String toString() {
    return "ChargePaymentCommand[messageId=" + messageId + ", orderId=" + orderId
        + ", amount=" + amount + " " + currency + ", cardToken=***]";
  }
}