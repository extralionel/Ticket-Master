package io.moji.conference.inventory.domain;

import io.moji.conference.inventory.domain.exception.StockException;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public record StockReservation(UUID orderId, UUID ticketTypeId, int quantity, Instant expiresAt) {
  public StockReservation {
    Objects.requireNonNull(orderId, "Order id must not be null");
    Objects.requireNonNull(ticketTypeId, "Ticket type id must not be null");
    Objects.requireNonNull(expiresAt, "expiresAt must not be null");

    if (quantity <= 0) {
      throw new StockException("Quantity must be greater than 0: " + quantity);
    }
  }
}
