package io.moji.conference.orders.adapter.in.web.dto;

import io.moji.conference.orders.domain.Order;
import io.moji.conference.orders.domain.OrderLine;
import io.moji.conference.orders.domain.OrderStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record OrderResponse(
    UUID id,
    String buyerEmail,
    UUID eventId,
    String status,
    Instant reservedUntil,
    BigDecimal total,
    Instant createdAt,
    List<LineResponse> lines) {

  public record LineResponse(
      UUID ticketTypeId, String ticketTypeName, BigDecimal unitPrice, int quantity,
      BigDecimal subtotal) {

    static LineResponse from(OrderLine line) {
      return new LineResponse(line.ticketTypeId(), line.ticketTypeName(),
          line.unitPrice().amount(), line.quantity().value(), line.subtotal().amount());
    }
  }

  public static OrderResponse from(Order order) {
    return new OrderResponse(
        order.getId().value(),
        order.getBuyerEmail(),
        order.getEventId(),
        statusName(order.getStatus()),
        reservedUntil(order.getStatus()),
        order.total().amount(),
        order.getCreatedAt(),
        order.getLines().stream().map(LineResponse::from).toList());
  }

  // The API exposes a stable name, not the Java class. No default: a new state must be named here
  private static String statusName(OrderStatus status) {
    return switch (status) {
      case OrderStatus.Pending _ -> "PENDING";
      case OrderStatus.Reserved _ -> "RESERVED";
      case OrderStatus.AwaitingPayment _ -> "AWAITING_PAYMENT";
      case OrderStatus.Paid _ -> "PAID";
      case OrderStatus.Confirmed _ -> "CONFIRMED";
      case OrderStatus.Cancelled _ -> "CANCELLED";
      case OrderStatus.Expired _ -> "EXPIRED";
    };
  }

  // The tickets are held until this instant while the order is reserved or being paid
  private static Instant reservedUntil(OrderStatus status) {
    return switch (status) {
      case OrderStatus.Reserved r -> r.reservedUntil();
      case OrderStatus.AwaitingPayment a -> a.reservedUntil();
      case OrderStatus.Pending _, OrderStatus.Paid _, OrderStatus.Confirmed _,
           OrderStatus.Cancelled _, OrderStatus.Expired _ -> null;
    };
  }
}