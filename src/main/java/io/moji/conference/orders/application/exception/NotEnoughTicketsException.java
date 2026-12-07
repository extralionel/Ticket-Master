package io.moji.conference.orders.application.exception;

import java.util.UUID;

public class NotEnoughTicketsException extends RuntimeException {

  public NotEnoughTicketsException(UUID ticketTypeId, int requested, int available) {
    super("Not enough tickets for ticket type " + ticketTypeId + ": requested " + requested
        + ", available " + available);
  }
}