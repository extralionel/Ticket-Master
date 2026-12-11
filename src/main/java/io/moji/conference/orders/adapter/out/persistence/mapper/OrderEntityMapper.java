package io.moji.conference.orders.adapter.out.persistence.mapper;

import io.moji.conference.orders.adapter.out.persistence.entity.OrderEntity;
import io.moji.conference.orders.adapter.out.persistence.entity.OrderLineEmbeddable;
import io.moji.conference.orders.domain.Order;
import io.moji.conference.orders.domain.OrderLine;
import io.moji.conference.orders.domain.OrderStatus;
import io.moji.conference.orders.domain.OrderStatus.AwaitingPayment;
import io.moji.conference.orders.domain.OrderStatus.Cancelled;
import io.moji.conference.orders.domain.OrderStatus.Confirmed;
import io.moji.conference.orders.domain.OrderStatus.Expired;
import io.moji.conference.orders.domain.OrderStatus.Paid;
import io.moji.conference.orders.domain.OrderStatus.Pending;
import io.moji.conference.orders.domain.OrderStatus.Reserved;
import io.moji.conference.orders.domain.id.BuyerId;
import io.moji.conference.orders.domain.id.OrderId;
import io.moji.conference.orders.domain.model.Money;
import io.moji.conference.orders.domain.model.Quantity;
import java.time.Instant;
import java.util.List;

public final class OrderEntityMapper {

  private OrderEntityMapper() {
  }

  public static Order toDomain(OrderEntity entity) {
    List<OrderLine> lines = entity.getLines().stream()
        .map(line -> new OrderLine(
            line.getTicketTypeId(),
            line.getTicketTypeName(),
            new Money(line.getUnitPrice()),
            new Quantity(line.getQuantity())))
        .toList();

    return Order.reconstitute(
        new OrderId(entity.getId()),
        new BuyerId(entity.getBuyerId()),
        entity.getBuyerEmail(),
        entity.getEventId(),
        lines,
        toStatus(entity),
        entity.getCreatedAt());
  }

  public static OrderEntity toNewEntity(Order order) {
    List<OrderLineEmbeddable> lines = order.getLines().stream()
        .map(line -> new OrderLineEmbeddable(
            line.ticketTypeId(),
            line.ticketTypeName(),
            line.unitPrice().amount(),
            line.quantity().value()))
        .toList();
    OrderEntity entity = new OrderEntity(order.getId().value(), order.getBuyerId().value(), order.getBuyerEmail(),
        order.getEventId(), order.getCreatedAt(), lines);
    copyState(order, entity);
    return entity;
  }

  /**
   * Lines never change after the order is placed: only the state is copied on updates.
   */
  public static void copyState(Order order, OrderEntity entity) {
    StateColumns columns = toColumns(order.getStatus());
    entity.updateState(columns.status(), columns.reservedUntil(), columns.paymentReference(),
        columns.cancellationReason(), columns.statusChangedAt());
  }

  // Domain -> database: a switch over the sealed type, no default.
  // A new state will not compile until we decide how to store it
  private static StateColumns toColumns(OrderStatus status) {
    return switch (status) {
      case Pending _ -> new StateColumns("PENDING", null, null, null, null);
      case Reserved r -> new StateColumns("RESERVED", r.reservedUntil(), null, null, null);
      case Paid p -> new StateColumns("PAID", null, p.paymentReference(), null, p.paidAt());
      case AwaitingPayment a -> new StateColumns("AWAITING_PAYMENT", a.reservedUntil(), null, null, a.requestedAt());
      case Confirmed c ->
          new StateColumns("CONFIRMED", null, c.paymentReference(), null, c.confirmedAt());
      case Cancelled c -> new StateColumns("CANCELLED", null, null, c.reason(), c.cancelledAt());
      case Expired e -> new StateColumns("EXPIRED", null, null, null, e.expiredAt());
    };
  }

  // Database -> domain: here the input is a String, so a default IS needed. It catches
  // corrupt data; the records' own validation catches missing columns
  private static OrderStatus toStatus(OrderEntity entity) {
    return switch (entity.getStatus()) {
      case "PENDING" -> new Pending();
      case "RESERVED" -> new Reserved(entity.getReservedUntil());
      case "AWAITING_PAYMENT" -> new AwaitingPayment(entity.getReservedUntil(), entity.getStatusChangedAt());
      case "PAID" -> new Paid(entity.getPaymentReference(), entity.getStatusChangedAt());
      case "CONFIRMED" -> new Confirmed(entity.getPaymentReference(), entity.getStatusChangedAt());
      case "CANCELLED" ->
          new Cancelled(entity.getCancellationReason(), entity.getStatusChangedAt());
      case "EXPIRED" -> new Expired(entity.getStatusChangedAt());
      default -> throw new IllegalStateException(
          "Unknown order status in database: " + entity.getStatus());
    };
  }

  private record StateColumns(String status, Instant reservedUntil, String paymentReference,
    String cancellationReason, Instant statusChangedAt) {
  }
}