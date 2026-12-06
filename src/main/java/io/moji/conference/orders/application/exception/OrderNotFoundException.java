package io.moji.conference.orders.application.exception;

import io.moji.conference.orders.domain.id.OrderId;

public class OrderNotFoundException extends RuntimeException {

  public OrderNotFoundException(OrderId id) {
    super("Order not found: " + id.value());
  }

  public OrderNotFoundException(String message) {
    super(message);
  }
}
