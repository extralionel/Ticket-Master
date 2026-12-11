package io.moji.conference.orders.domain;

import io.moji.conference.orders.domain.OrderStatus.AwaitingPayment;
import io.moji.conference.orders.domain.OrderStatus.Cancelled;
import io.moji.conference.orders.domain.OrderStatus.Confirmed;
import io.moji.conference.orders.domain.OrderStatus.Expired;
import io.moji.conference.orders.domain.OrderStatus.Paid;
import io.moji.conference.orders.domain.OrderStatus.Pending;
import io.moji.conference.orders.domain.OrderStatus.Reserved;
import io.moji.conference.orders.domain.exception.OrderException;
import io.moji.conference.orders.domain.exception.OrderStateException;
import io.moji.conference.orders.domain.id.BuyerId;
import io.moji.conference.orders.domain.id.OrderId;
import io.moji.conference.orders.domain.model.Money;
import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

public class Order {

  // This can be changed to spring app property
  public static final int MAX_TICKETS_PER_ORDER = 6;

  private final OrderId id;
  private final BuyerId buyerId;
  private final String buyerEmail;
  private final UUID eventId;
  private final List<OrderLine> lines;
  private OrderStatus status;
  private final Instant createdAt;

  private Order(OrderId id, BuyerId buyerId, String buyerEmail, UUID eventId, List<OrderLine> lines,
      OrderStatus status, Instant createdAt) {
    this.id = Objects.requireNonNull(id, "Order id must not be null");
    this.buyerId = Objects.requireNonNull(buyerId, "Buyer id must not be null");
    this.buyerEmail = validEmail(buyerEmail);
    this.eventId = Objects.requireNonNull(eventId, "Event id must not be null");
    this.lines = validLines(lines);
    this.status = Objects.requireNonNull(status, "Status must not be null");
    this.createdAt = Objects.requireNonNull(createdAt, "createdAt must not be null");
  }

  /**
   * A new order always starts as Pending.
   */
  public static Order place(BuyerId buyerId, String buyerEmail, UUID eventId, List<OrderLine> lines,
      Instant now) {
    return new Order(OrderId.newId(), buyerId, buyerEmail, eventId, lines, new Pending(), now);
  }

  public static Order reconstitute(OrderId id, BuyerId buyerId, String buyerEmail, UUID eventId,
      List<OrderLine> lines, OrderStatus status, Instant createdAt) {
    return new Order(id, buyerId, buyerEmail, eventId, lines, status, createdAt);
  }

  public boolean isOwnedBy(BuyerId candidate) {
    return buyerId.equals(candidate);
  }

  public BuyerId getBuyerId() {
    return buyerId;
  }

  public void reserve(Instant reservedUntil) {
    status = switch (status) {
      case Pending _ -> new Reserved(reservedUntil);
      case Reserved _, AwaitingPayment _, Paid _, Confirmed _, Cancelled _, Expired _ ->
          throw illegal("reserve");
    };
  }

  /**
   * Start of the payment SAGA: only while the reservation is still valid.
   */
  public void requestPayment(Instant now) {
    status = switch (status) {
      case Reserved r when now.isAfter(r.reservedUntil()) ->
          throw new OrderStateException("Reservation expired at " + r.reservedUntil());
      case Reserved r -> new AwaitingPayment(r.reservedUntil(), now);
      case Pending _, AwaitingPayment _, Paid _, Confirmed _, Cancelled _, Expired _ ->
          throw illegal("request payment for");
    };
  }

  /**
   * No reservedUntil check here: the reservation was valid when the buyer paid, and the semantic
   * lock (AwaitingPayment) has protected it since. Checking it again would cancel an order the
   * buyer has already been charged for, just because the gateway was slow.
   */
  public void pay(String paymentReference, Instant now) {
    status = switch (status) {
      case AwaitingPayment _ -> new Paid(paymentReference, now);
      case Pending _, Reserved _, Paid _, Confirmed _, Cancelled _, Expired _ ->
          throw illegal("pay");
    };
  }

  public void confirm(Instant now) {
    status = switch (status) {
      case Paid p -> new Confirmed(p.paymentReference(), now);
      case Pending _, Reserved _, AwaitingPayment _, Confirmed _, Cancelled _, Expired _ ->
          throw illegal("confirm");
    };
  }

  public void cancel(String reason, Instant now) {
    status = switch (status) {
      case Pending _, Reserved _, AwaitingPayment _ -> new Cancelled(reason, now);
      case Paid _, Confirmed _, Cancelled _, Expired _ -> throw illegal("cancel");
    };
  }

  public void expire(Instant now) {
    status = switch (status) {
      case Reserved r when now.isAfter(r.reservedUntil()) -> new Expired(now);
      case Reserved r -> throw new OrderStateException("Reservation is valid until " + r.reservedUntil());
      case Pending _, AwaitingPayment _, Paid _, Confirmed _, Cancelled _, Expired _ ->
          throw illegal("expire");
    };
  }

  public boolean isFinal() {
    return switch (status) {
      case Confirmed _, Cancelled _, Expired _ -> true;
      case Pending _, Reserved _, AwaitingPayment _, Paid _ -> false;
    };
  }

  public Money total() {
    return lines.stream().map(OrderLine::subtotal).reduce(Money.ZERO, Money::plus);
  }

  public int totalTickets() {
    return lines.stream().mapToInt(line -> line.quantity().value()).sum();
  }

  private OrderStateException illegal(String action) {
    return new OrderStateException(
        "Cannot " + action + " an order in state " + status.getClass().getSimpleName());
  }

  private static String validEmail(String email) {
    if (email == null || email.isBlank() || !email.contains("@") || email.length() > 254) {
      throw new OrderException("A valid buyer email is required");
    }
    return email.strip().toLowerCase();
  }

  private static List<OrderLine> validLines(List<OrderLine> lines) {
    if (lines == null || lines.isEmpty()) {
      throw new OrderException("An order needs at least one line");
    }
    Set<UUID> ticketTypes = new HashSet<>();
    int tickets = 0;
    for (OrderLine line : lines) {
      if (!ticketTypes.add(line.ticketTypeId())) {
        throw new OrderException("Duplicate line for ticket type " + line.ticketTypeId());
      }
      tickets += line.quantity().value();
    }
    if (tickets > MAX_TICKETS_PER_ORDER) {
      throw new OrderException(
          "An order can have at most " + MAX_TICKETS_PER_ORDER + " tickets, got " + tickets);
    }
    return List.copyOf(lines);
  }

  public OrderId getId() {
    return id;
  }

  public String getBuyerEmail() {
    return buyerEmail;
  }

  public UUID getEventId() {
    return eventId;
  }

  public List<OrderLine> getLines() {
    return lines;
  }

  public OrderStatus getStatus() {
    return status;
  }

  public Instant getCreatedAt() {
    return createdAt;
  }
}
