package io.moji.conference.inventory.api;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/** What other modules may ask inventory. */
public interface InventoryApi {

  /**
   * Reserves every requested quantity for the order, or none of them.
   *
   * @param quantities ticket type id -> number of tickets
   * @throws InsufficientStockException if any ticket type doesn't have enough tickets left
   */
  void reserve(UUID orderId, Map<UUID, Integer> quantities, Instant expiresAt);

  /**
   * Returns the order's held tickets to stock and deletes its reservations.
   * Idempotent: releasing an order with no reservations left does nothing.
   */
  void release(UUID orderId);

  /**
   * The order was paid: its held tickets become sold (reserved → sold) and its reservations
   * are deleted. Idempotent: confirming an order with no reservations left does nothing.
   */
  void confirm(UUID orderId);
}