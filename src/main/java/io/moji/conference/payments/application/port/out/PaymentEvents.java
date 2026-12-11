package io.moji.conference.payments.application.port.out;

import io.moji.conference.payments.domain.Payment;

/** Publishes the result of a charge (outbox). Must run inside the caller's transaction. */
public interface PaymentEvents {
  void paymentCompleted(Payment payment);
}