package io.moji.conference.orders.application.port.in.usecase;

import java.util.UUID;

public interface CancelOrdersForEventUseCase {

  /** Cancels every order of the event that is not final yet. Returns how many were cancelled. */
  int cancelOrdersForEvent(UUID eventId, String reason);
}