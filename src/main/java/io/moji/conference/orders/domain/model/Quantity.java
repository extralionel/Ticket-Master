package io.moji.conference.orders.domain.model;

import io.moji.conference.orders.domain.exception.OrderException;

public record Quantity(int value) {

  public Quantity {
    if (value <= 0) {
      throw new OrderException("Quantity must be greater than 0: " + value);
    }
  }
}