package io.moji.conference.orders.domain.exception;

/**
 * The order's current state doesn't allow the action (pay twice, pay after expiry...).
 * A conflict with the current state (409), unlike a broken rule in the request (422).
 */
public class OrderStateException extends OrderException {
  public OrderStateException(String message) {
    super(message);
  }
}