package io.moji.conference.orders.application.exception;

import java.util.Set;
import java.util.UUID;

public class TicketTypeNotAvailableException extends RuntimeException {

  public TicketTypeNotAvailableException(UUID eventId, Set<UUID> ticketTypeIds) {
    super("Ticket types " + ticketTypeIds + " are not available for event " + eventId);
  }
}
