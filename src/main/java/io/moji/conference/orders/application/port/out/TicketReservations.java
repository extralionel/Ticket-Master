package io.moji.conference.orders.application.port.out;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/** Holds tickets for an order. Today an adapter over InventoryApi; in Phase 6, a SAGA step. */
public interface TicketReservations {

  /**
   * @param quantities ticket type id -> number of tickets
   * @throws io.moji.conference.orders.application.exception.NotEnoughTicketsException
   */
  void reserve(UUID orderId, Map<UUID, Integer> quantities, Instant until);

  /** Returns the order's tickets to stock. Idempotent. */
  void release(UUID orderId);

  /** The order's held tickets become sold. Idempotent. */
  void confirm(UUID orderId);
}