package io.moji.conference.orders.application.exception;

public class TicketTypeNotAvailableException extends RuntimeException {

  public TicketTypeNotAvailableException(String message) {
    super(message);
  }
}
