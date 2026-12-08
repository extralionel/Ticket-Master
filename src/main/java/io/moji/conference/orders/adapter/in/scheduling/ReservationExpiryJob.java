package io.moji.conference.orders.adapter.in.scheduling;

import io.moji.conference.orders.application.port.in.usecase.ExpireReservationsUseCase;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class ReservationExpiryJob {

  private final ExpireReservationsUseCase expireReservations;


  public ReservationExpiryJob(ExpireReservationsUseCase expireReservations) {
    this.expireReservations = expireReservations;
  }

  @Scheduled(fixedDelayString = "${ticketflow.orders.expiry-interval:PT30S}",
      initialDelayString = "${ticketflow.orders.expiry-interval:PT30S}")
  void expireOverdueReservations() {
    int expired = expireReservations.expireOverdueReservations();
    if (expired > 0) {
      log.info("Expiry job: {} reservations expired", expired);
    }
  }
}
