package io.moji.conference.inventory.application.port.out;

import io.moji.conference.inventory.domain.StockReservation;
import java.util.List;

public interface StockReservationRepository {
  void saveAll(List<StockReservation> reservations);
}