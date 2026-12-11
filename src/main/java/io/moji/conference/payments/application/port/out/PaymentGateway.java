package io.moji.conference.payments.application.port.out;

import io.moji.conference.payments.domain.ChargeResult;
import java.math.BigDecimal;

public interface PaymentGateway {

  /**
   * Charges the card. Same idempotency key → same result, and the card is charged only once.
   *
   * @throws TransientGatewayFailure if the gateway can't answer right now (worth retrying)
   */
  ChargeResult charge(String idempotencyKey, BigDecimal amount, String currency, String cardToken);
}