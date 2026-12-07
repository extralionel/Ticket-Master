package io.moji.conference.inventory.adapter.out.persistence.repository;

import io.moji.conference.inventory.adapter.out.persistence.entity.StockReservationEntity;
import io.moji.conference.inventory.adapter.out.persistence.entity.StockReservationId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SpringDataStockReservationRepository extends JpaRepository<StockReservationEntity, StockReservationId> {

}
