package io.moji.conference.orders.application.exception;

import java.util.UUID;

public class EventNotOnSaleException extends RuntimeException {
  public EventNotOnSaleException(UUID eventId) {
    super("Event " + eventId + " is not on sale");
  }
}
