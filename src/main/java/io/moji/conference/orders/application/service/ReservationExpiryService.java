package io.moji.conference.orders.application.service;

import io.moji.conference.orders.api.events.OrderExpired;
import io.moji.conference.orders.application.port.in.usecase.ExpireReservationsUseCase;
import io.moji.conference.orders.application.port.out.OrderEventPublisher;
import io.moji.conference.orders.application.port.out.OrderRepository;
import io.moji.conference.orders.application.port.out.TicketReservations;
import io.moji.conference.orders.domain.Order;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

@Slf4j
@Service
public class ReservationExpiryService implements ExpireReservationsUseCase {

  private static final int BATCH_SIZE = 100;

  private final OrderEventPublisher events;
  private final OrderRepository orders;
  private final TicketReservations reservations;
  private final TransactionTemplate transactions;
  private final Clock clock;

  public ReservationExpiryService(OrderEventPublisher events, OrderRepository orders,
      TicketReservations reservations, TransactionTemplate transactions, Clock clock) {
    this.events = events;
    this.orders = orders;
    this.reservations = reservations;
    this.transactions = transactions;
    this.clock = clock;
  }

  @Override
  public int expireOverdueReservations() {
    int total = 0;
    int expired;

    do {
      // One transaction PER BATCH, not one for everything:
      // - locks are held for one batch only, not for the whole run
      // - a failure rolls back its own batch, not the work already done
      // TransactionTemplate, not @Transactional on a private method: a call from inside the
      // class doesn't go through the Spring proxy, so the annotation would be ignored
      expired = Objects.requireNonNull(transactions.execute(status -> expireBatch()));
      total += expired;
    } while (expired == BATCH_SIZE);

    return total;
  }

  private int expireBatch() {
    Instant now = Instant.now(clock);
    List<Order> overdue = orders.lockOverdueReservations(now, BATCH_SIZE);
    for (Order order : overdue) {
      order.expire(now);                            // the domain decides: Reserved -> Expired
      reservations.release(order.getId().value());  // inventory follows, in the same transaction
      orders.save(order);
      events.publish(new OrderExpired(
          order.getId().value(), order.getEventId(), order.getBuyerEmail(), now));
      log.info("Order {} expired, tickets released", order.getId().value());
    }
    return overdue.size();
  }
}
