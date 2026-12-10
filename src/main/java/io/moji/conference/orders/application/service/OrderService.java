package io.moji.conference.orders.application.service;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.moji.conference.orders.api.events.OrderCancelled;
import io.moji.conference.orders.api.events.OrderPlaced;
import io.moji.conference.orders.application.exception.EventNotOnSaleException;
import io.moji.conference.orders.application.exception.OrderNotFoundException;
import io.moji.conference.orders.application.exception.TicketTypeNotAvailableException;
import io.moji.conference.orders.application.port.in.command.Actor;
import io.moji.conference.orders.application.port.in.command.PlaceOrderCommand;
import io.moji.conference.orders.application.port.in.command.PlaceOrderCommand.Line;
import io.moji.conference.orders.application.port.in.query.GetOrderQuery;
import io.moji.conference.orders.application.port.in.query.ListOrdersQuery;
import io.moji.conference.orders.application.port.in.usecase.CancelOrdersForEventUseCase;
import io.moji.conference.orders.application.port.in.usecase.PlaceOrderUseCase;
import io.moji.conference.orders.application.port.out.OrderEventPublisher;
import io.moji.conference.orders.application.port.out.OrderRepository;
import io.moji.conference.orders.application.port.out.TicketCatalogue;
import io.moji.conference.orders.application.port.out.TicketOffer;
import io.moji.conference.orders.application.port.out.TicketReservations;
import io.moji.conference.orders.domain.Order;
import io.moji.conference.orders.domain.OrderLine;
import io.moji.conference.orders.domain.OrderStatus.Reserved;
import io.moji.conference.orders.domain.id.BuyerId;
import io.moji.conference.orders.domain.id.OrderId;
import io.moji.conference.orders.domain.model.Quantity;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.resilience.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class OrderService implements PlaceOrderUseCase, GetOrderQuery, ListOrdersQuery, CancelOrdersForEventUseCase {

  private final OrderEventPublisher eventPublisher;
  private final OrderRepository repository;
  private final TicketCatalogue catalogue;
  private final TicketReservations reservations;

  private final Duration reservationTtl;
  private final Counter placeOrderAttempts;
  private final Clock clock;

  public OrderService(OrderEventPublisher eventPublisher, OrderRepository repository, TicketCatalogue catalogue,
      TicketReservations reservations, Clock clock, MeterRegistry meterRegistry,
      @Value("${ticketflow.orders.reservation-ttl:15m}") Duration reservationTtl) {
    this.eventPublisher = eventPublisher;
    this.repository = repository;
    this.catalogue = catalogue;
    this.reservations = reservations;

    this.reservationTtl = reservationTtl;
    this.clock = clock;
    this.placeOrderAttempts = Counter.builder("orders.place.attempts")
        .description("Invocations of placeOrder, retries included")
        .register(meterRegistry);
  }

  @Override
  @Transactional(readOnly = true)
  public Order getOrder(OrderId id, Actor actor) {
    Order order = repository.findById(id).orElseThrow(() -> new OrderNotFoundException(id));
    if (!actor.admin() && !order.isOwnedBy(new BuyerId(actor.userId()))) {
      throw new OrderNotFoundException(id);
    }
    return order;
  }

  // Retry is the OUTER advice: each attempt runs in a fresh transaction that re-reads the stock.
  // Only optimistic conflicts are retried: retrying "not enough tickets" would be pointless.
  // Up to 5 attempts, waiting 20 ms, 40 ms, 80 ms... (max 200 ms) with jitter, so retries
  // don't all collide again at the same instant
  @Override
  @Transactional
  @Retryable(includes = OptimisticLockingFailureException.class,
      maxRetries = 4, delay = 20, jitter = 10, multiplier = 2, maxDelay = 200)
  public Order placeOrder(PlaceOrderCommand command) {
    placeOrderAttempts.increment();

    Set<UUID> requested = command.lines().stream()
        .map(Line::ticketTypeId)
        .collect(Collectors.toSet());

    // One call for all the lines: one query today, one HTTP request in Phase 6
    Map<UUID, TicketOffer> offers = catalogue.findOffers(command.eventId(), requested).stream()
        .collect(Collectors.toMap(TicketOffer::ticketTypeId, Function.identity()));

    Set<UUID> missing = new HashSet<>(requested);
    missing.removeAll(offers.keySet());
    if (!missing.isEmpty()) {
      throw new TicketTypeNotAvailableException(command.eventId(), missing);
    }

    if (offers.values().stream().anyMatch(offer -> !offer.onSale())) {
      throw new EventNotOnSaleException(command.eventId());
    }

    List<OrderLine> lines = command.lines().stream()
        .map(line -> {
          TicketOffer offer = offers.get(line.ticketTypeId());
          return new OrderLine(offer.ticketTypeId(), offer.name(), offer.unitPrice(),
              new Quantity(line.quantity()));
        })
        .toList();

    Instant now = Instant.now(clock);
    Order order = Order.place(command.buyerId(), command.buyerEmail(), command.eventId(), lines, now);

    Instant reservedUntil = now.plus(reservationTtl);
    Map<UUID, Integer> quantities = order.getLines().stream()
        .collect(Collectors.toMap(OrderLine::ticketTypeId, line -> line.quantity().value()));
    reservations.reserve(order.getId().value(), quantities, reservedUntil);
    order.reserve(reservedUntil);

    Order saved = repository.save(order);
    // Same transaction: if anything rolls back (including a @Retryable retry), so does this
    eventPublisher.publish(new OrderPlaced(
        saved.getId().value(), saved.getEventId(), saved.getBuyerEmail(),
        saved.total().amount(), reservedUntil, now));
    return saved;
  }

  @Override
  @Transactional
  @Retryable(includes = OptimisticLockingFailureException.class,
      maxRetries = 3, delay = 50, jitter = 25, multiplier = 2)
  public int cancelOrdersForEvent(UUID eventId, String reason) {
    Instant now = Instant.now(clock);

    List<Order> orders = repository.findCancellableByEventId(eventId);
    for (Order order : orders) {
      boolean holdsTickets = order.getStatus() instanceof Reserved;
      order.cancel(reason, now);
      if (holdsTickets) {
        reservations.release(order.getId().value());
      }

      repository.save(order);
      eventPublisher.publish(new OrderCancelled(
          order.getId().value(), order.getEventId(), order.getBuyerEmail(), reason, now));
    }

    return orders.size();
  }

  @Override
  @Transactional(readOnly = true)
  public List<Order> listOrders(BuyerId buyerId, int limit) {
    return repository.findByBuyer(buyerId, limit);
  }
}
