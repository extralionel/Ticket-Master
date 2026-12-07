package io.moji.conference.inventory.api;

import java.util.UUID;

public class InsufficientStockException extends RuntimeException {

  private final UUID ticketTypeId;
  private final int requested;
  private final int available;

  public InsufficientStockException(UUID ticketTypeId, int requested, int available) {
    super("Not enough tickets for ticket type " + ticketTypeId + ": requested " + requested
        + ", available " + available);
    this.ticketTypeId = ticketTypeId;
    this.requested = requested;
    this.available = available;
  }

  public UUID ticketTypeId() {
    return ticketTypeId;
  }

  public int requested() {
    return requested;
  }

  public int available() {
    return available;
  }
}