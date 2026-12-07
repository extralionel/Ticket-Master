package io.moji.conference.inventory.adapter.out.persistence;

import io.moji.conference.inventory.adapter.out.persistence.entity.StockReservationEntity;
import io.moji.conference.inventory.adapter.out.persistence.entity.StockReservationId;
import io.moji.conference.inventory.adapter.out.persistence.repository.SpringDataStockReservationRepository;
import io.moji.conference.inventory.application.port.out.StockReservationRepository;
import io.moji.conference.inventory.domain.StockReservation;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class StockReservationPersistenceAdapter implements StockReservationRepository {

  private final SpringDataStockReservationRepository repository;

  public StockReservationPersistenceAdapter(SpringDataStockReservationRepository  repository) {
    this.repository = repository;
  }

  @Override
  public void saveAll(List<StockReservation> reservations) {
    repository.saveAll(reservations.stream()
        .map(reservation -> new StockReservationEntity(
            new StockReservationId(reservation.orderId(), reservation.ticketTypeId()),
            reservation.quantity(),
            reservation.expiresAt()))
        .toList());
  }
}
