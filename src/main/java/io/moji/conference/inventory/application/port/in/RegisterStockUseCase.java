package io.moji.conference.inventory.application.port.in;

import java.util.UUID;

public interface RegisterStockUseCase {

  /** Creates the stock for a new ticket type. Does nothing if it already exists (idempotent). */
  void registerStock(UUID eventId, UUID ticketTypeId, int quota);
}