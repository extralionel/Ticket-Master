package io.moji.conference.orders.application.port.in.usecase;

public interface ExpireReservationsUseCase {

  /** Expires every overdue reservation and releases its tickets. Returns how many expired. */
  int expireOverdueReservations();
}