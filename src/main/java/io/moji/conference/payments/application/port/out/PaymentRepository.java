package io.moji.conference.payments.application.port.out;

import io.moji.conference.payments.domain.Payment;
import java.util.UUID;

public interface PaymentRepository {
  boolean existsForOrder(UUID orderId);
  void save(Payment payment);
}
