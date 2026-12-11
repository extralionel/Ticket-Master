package io.moji.conference.payments.application.service;

import io.moji.conference.payments.application.port.in.command.ChargePaymentCommand;
import io.moji.conference.payments.application.port.in.usecase.ChargePaymentUseCase;
import io.moji.conference.payments.application.port.out.PaymentEvents;
import io.moji.conference.payments.application.port.out.PaymentGateway;
import io.moji.conference.payments.application.port.out.PaymentRepository;
import io.moji.conference.payments.application.port.out.ProcessedMessages;
import io.moji.conference.payments.domain.ChargeResult;
import io.moji.conference.payments.domain.Payment;
import java.time.Clock;
import java.time.Instant;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * The payments participant of the SAGA. Three layers of idempotency:
 * 1. inbox: the same message twice → skipped
 * 2. existsForOrder + UNIQUE(order_id): a second request for the same order → skipped
 * 3. gateway idempotency key (orderId): a retry after a crash never charges twice
 *
 * The gateway is called INSIDE the database transaction: simple, but it holds a connection
 * during a remote call. Acceptable here (fast fake gateway); with a slow real one you'd split
 * it into two transactions around the call (reflection question 3).
 */
@Slf4j
@Service
public class PaymentService implements ChargePaymentUseCase {

  static final String CONSUMER = "payment-requests";

  private final PaymentGateway gateway;
  private final PaymentRepository payments;
  private final PaymentEvents events;
  private final ProcessedMessages processed;
  private final Clock clock;

  public PaymentService(PaymentGateway gateway, PaymentRepository payments, PaymentEvents events,
      ProcessedMessages processed, Clock clock) {
    this.gateway = gateway;
    this.payments = payments;
    this.events = events;
    this.processed = processed;
    this.clock = clock;
  }

  @Override
  public void charge(ChargePaymentCommand command) {
    if (!processed.markProcessed(command.messageId(), CONSUMER)) {
      log.info("Message {} already processed: duplicate, skipped", command.messageId());
      return;
    }

    if (payments.existsForOrder(command.orderId())) {
      log.warn("Order {} already has a payment: request ignored", command.orderId());
      return;
    }

    ChargeResult result = gateway.charge(command.orderId().toString(), command.amount(),
        command.currency(), command.cardToken());
    Payment payment = Payment.record(command.orderId(), command.amount(), command.currency(), result,
        Instant.now(clock));
    payments.save(payment);
    events.paymentCompleted(payment);
    log.info("Payment {} for order {}: {}", payment.id(), payment.orderId(),
        result.getClass().getSimpleName());
  }
}
