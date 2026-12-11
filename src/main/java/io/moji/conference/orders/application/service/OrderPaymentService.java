package io.moji.conference.orders.application.service;


import io.moji.conference.orders.api.events.OrderCancelled;
import io.moji.conference.orders.api.events.OrderConfirmed;
import io.moji.conference.orders.api.events.PaymentRequested;
import io.moji.conference.orders.application.exception.OrderNotFoundException;
import io.moji.conference.orders.application.port.in.command.RequestPaymentCommand;
import io.moji.conference.orders.application.port.in.usecase.HandlePaymentResultUseCase;
import io.moji.conference.orders.application.port.in.usecase.RequestPaymentUseCase;
import io.moji.conference.orders.application.port.out.OrderEventPublisher;
import io.moji.conference.orders.application.port.out.OrderRepository;
import io.moji.conference.orders.application.port.out.ProcessedMessages;
import io.moji.conference.orders.application.port.out.TicketReservations;
import io.moji.conference.orders.domain.Order;
import io.moji.conference.orders.domain.id.BuyerId;
import io.moji.conference.orders.domain.id.OrderId;
import java.time.Clock;
import java.time.Instant;
import java.util.UUID;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * The orders participant of the payment SAGA (choreography). Each method is ONE local
 * transaction: state change + inventory step + outgoing event (outbox) + inbox row.
 */
@Slf4j
@Service
public class OrderPaymentService implements RequestPaymentUseCase, HandlePaymentResultUseCase {

  /** Inbox key. Don't change the name. */
  private static final String CONSUMER = "order-payments";
  private static final String CURRENCY = "EUR";

  private final OrderRepository repository;
  private final TicketReservations reservations;
  private final OrderEventPublisher events;
  private final ProcessedMessages processed;
  private final Clock clock;

  public OrderPaymentService(OrderRepository repository, TicketReservations reservations,
      OrderEventPublisher events, ProcessedMessages processed, Clock clock) {
    this.repository = repository;
    this.reservations = reservations;
    this.events = events;
    this.processed = processed;
    this.clock = clock;
  }

  @Override
  @Transactional
  public void paymentSucceeded(UUID messageId, OrderId orderId, String paymentReference) {
    if (isDuplicate(messageId)) {
      return;
    }

    Order order = load(orderId);
    Instant now = Instant.now(clock);

    order.pay(paymentReference, now);
    reservations.confirm(orderId.value());
    order.confirm(now);
    repository.save(order);

    events.publish(new OrderConfirmed(orderId.value(), order.getEventId(), order.getBuyerEmail(),
        paymentReference, now));
  }

  @Override
  @Transactional
  public void paymentFailed(UUID messageId, OrderId orderId, String reason) {
    if (isDuplicate(messageId)) {
      return;
    }

    Order order = load(orderId);
    Instant now = Instant.now(clock);
    String cancellation = "Payment declined: " + reason;

    order.cancel(cancellation, now);
    reservations.release(orderId.value());
    repository.save(order);

    events.publish(new OrderCancelled(orderId.value(), order.getEventId(),
        order.getBuyerEmail(), cancellation, now));
  }

  // TODO: Can you explain this because i dont understand why the second pay clicks fails because of the version lock
  /**
   * Step 1. Two concurrent "pay" clicks: the second one fails on @Version
   * (optimistic lock → 409) or, if it reads after the commit, on the state (→ 409).
   */
  @Override
  @Transactional
  public Order requestPayment(RequestPaymentCommand command) {
    Order order = repository.findById(command.orderId())
        .filter(candidate -> candidate.isOwnedBy(new BuyerId(command.actor().userId())))
        .orElseThrow(() -> new OrderNotFoundException(command.orderId()));

    Instant now = Instant.now(clock);
    order.requestPayment(now);

    Order saved = repository.save(order);
    events.publish(new PaymentRequested(saved.getId().value(), saved.getBuyerId().value(), saved.total()
        .amount(), CURRENCY, command.cardToken(), now));

    return saved;
  }

  private Order load(OrderId orderId) {
    return repository.findById(orderId).orElseThrow(() -> new OrderNotFoundException(orderId));
  }

  private boolean isDuplicate(UUID messageId) {
    if (processed.markProcessed(messageId, CONSUMER)) {
      return false;
    }

    log.info("Message {} already processed by {}: duplicate, skipped", messageId, CONSUMER);
    return true;
  }
}
