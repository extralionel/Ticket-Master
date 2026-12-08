package io.moji.conference.inventory.adapter.out.persistence.repository;

import io.moji.conference.inventory.adapter.out.persistence.entity.StockReservationEntity;
import io.moji.conference.inventory.adapter.out.persistence.entity.StockReservationId;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface SpringDataStockReservationRepository extends JpaRepository<StockReservationEntity, StockReservationId> {
  // FOR UPDATE: two concurrent releases of the same order can't both read the reservations.
  // The second one waits, and after the first commits it finds nothing left to release
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("SELECT R FROM StockReservationEntity R WHERE R.id.orderId = :orderId "
      + "ORDER BY R.id.ticketTypeId")
  List<StockReservationEntity> lockByOrderId(UUID orderId);

  @Modifying
  @Query("DELETE FROM StockReservationEntity R WHERE R.id.orderId = :orderId")
  int deleteByOrderId(UUID orderId);
}
