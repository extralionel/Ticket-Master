package io.moji.conference.orders.domain;

import io.moji.conference.orders.domain.exception.OrderException;
import io.moji.conference.orders.domain.model.Money;
import io.moji.conference.orders.domain.model.Quantity;
import java.util.Objects;
import java.util.UUID;

public record OrderLine(UUID ticketTypeId, String ticketTypeName, Money unitPrice, Quantity quantity) {
  public OrderLine {
    Objects.requireNonNull(ticketTypeId, "Ticket type id must not be null");
    Objects.requireNonNull(unitPrice, "Unit price must not be null");
    Objects.requireNonNull(quantity, "Quantity must not be null");
    if (ticketTypeName == null || ticketTypeName.isBlank()) {
      throw new OrderException("Ticket type name must not be blank");
    }
    ticketTypeName = ticketTypeName.strip();
  }

  public Money subtotal() {
    return unitPrice.times(quantity.value());
  }
}
