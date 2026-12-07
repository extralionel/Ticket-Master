package io.moji.conference.inventory.adapter.out.persistence.repository;

import io.moji.conference.inventory.adapter.out.persistence.entity.TicketStockEntity;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SpringDataTicketStockRepository extends JpaRepository<TicketStockEntity, UUID> {

}
