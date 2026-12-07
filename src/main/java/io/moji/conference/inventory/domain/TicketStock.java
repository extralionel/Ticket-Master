package io.moji.conference.inventory.domain;

import io.moji.conference.inventory.domain.exception.StockException;
import java.util.Objects;
import java.util.UUID;

/**
 * Live availability of one ticket type. The quota is a copy of the catalogue's configuration;
 * reserved and sold change with every purchase and belong to inventory alone.
 */
public class TicketStock {

  private final UUID ticketTypeId;
  private final UUID eventId;
  private final int quota;
  private int reserved;
  private int sold;

  private TicketStock(UUID ticketTypeId, UUID eventId, int quota, int reserved, int sold) {
    this.ticketTypeId = Objects.requireNonNull(ticketTypeId, "Ticket type id must not be null");
    this.eventId = Objects.requireNonNull(eventId, "Event id must not be null");

    if (quota <= 0) {
      throw new StockException("Quota must be greater than 0: " + quota);
    }

    if (reserved < 0 || sold < 0 || reserved + sold > quota) {
      throw new StockException("Invalid stock for " + ticketTypeId + ": quota=" + quota
          + ", reserved=" + reserved + ", sold=" + sold);
    }

    this.quota = quota;
    this.reserved = reserved;
    this.sold = sold;
  }

  /** Stock for a ticket type the catalogue has just created: nothing reserved or sold. */
  public static TicketStock create(UUID ticketTypeId, UUID eventId, int quota) {
    return new TicketStock(ticketTypeId, eventId, quota, 0, 0);
  }

  public static TicketStock reconstitute(UUID ticketTypeId, UUID eventId, int quota,
      int reserved, int sold) {
    return new TicketStock(ticketTypeId, eventId, quota, reserved, sold);
  }

  public int available() {
    return quota - reserved - sold;
  }

  public void reserve(int quantity) {
    if (quantity <= 0) {
      throw new StockException("Quantity must be greater than 0: " + quantity);
    }
    if (quantity > available()) {
      throw new StockException("Not enough tickets for " + ticketTypeId + ": requested "
          + quantity + ", available " + available());
    }
    reserved += quantity;
  }

  public UUID ticketTypeId() {
    return ticketTypeId;
  }

  public UUID eventId() {
    return eventId;
  }

  public int quota() {
    return quota;
  }

  public int reserved() {
    return reserved;
  }

  public int sold() {
    return sold;
  }
}
