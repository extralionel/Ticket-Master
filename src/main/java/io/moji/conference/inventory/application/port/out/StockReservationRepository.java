package io.moji.conference.inventory.application.port.out;

import io.moji.conference.inventory.domain.StockReservation;
import java.util.List;
import java.util.UUID;

public interface StockReservationRepository {
  void saveAll(List<StockReservation> reservations);

  /** Loads and locks the order's reservations until the transaction ends. */
  List<StockReservation> lockByOrderId(UUID orderId);

  void deleteByOrderId(UUID orderId);
}