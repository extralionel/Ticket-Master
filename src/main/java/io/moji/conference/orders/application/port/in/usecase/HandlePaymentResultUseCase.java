package io.moji.conference.orders.application.port.in.usecase;

import io.moji.conference.orders.domain.id.OrderId;
import java.util.UUID;

/** The orders side of the SAGA: what happens when payments reports back. Idempotent. */
public interface HandlePaymentResultUseCase {
  void paymentSucceeded(UUID messageId, OrderId orderId, String paymentReference);
  void paymentFailed(UUID messageId, OrderId orderId, String reason);
}