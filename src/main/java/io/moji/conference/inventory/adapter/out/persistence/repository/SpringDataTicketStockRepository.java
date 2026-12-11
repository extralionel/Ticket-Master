package io.moji.conference.inventory.adapter.out.persistence.repository;

import io.moji.conference.inventory.adapter.out.persistence.entity.TicketStockEntity;
import jakarta.persistence.LockModeType;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface SpringDataTicketStockRepository extends JpaRepository<TicketStockEntity, UUID> {

  // PESSIMISTIC: SELECT ... FOR UPDATE. Other transactions wait on these rows until we commit.
  // ORDER BY: rows are always locked in the same order, so two orders can't deadlock
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("SELECT TS FROM TicketStockEntity TS WHERE TS.ticketTypeId IN :ids ORDER BY TS.ticketTypeId")
  List<TicketStockEntity> findAllByIdForUpdate(Collection<UUID> ids);

  // ATOMIC: the check and write in one statement. Returns 1 if reserved, 0 if not enough.
  // "versioned" also increments the version, so it stays consistent with @Version
  @Modifying(flushAutomatically = true)
  @Query("UPDATE VERSIONED TicketStockEntity TS SET TS.reserved = TS.reserved + :quantity WHERE "
      + "TS.ticketTypeId = :ticketTypeId AND TS.quota - TS.reserved - TS.sold >= :quantity")
  int tryReserve(UUID ticketTypeId, int quantity);

  // VERSIONED bumps the version (optimistic readers notice), and row locks are respected
  @Modifying(flushAutomatically = true)
  @Query("UPDATE VERSIONED TicketStockEntity TS SET TS.reserved = TS.reserved - :quantity "
      + "WHERE TS.ticketTypeId = :ticketTypeId AND TS.reserved >= :quantity")
  int tryRelease(UUID ticketTypeId, int quantity);

  // reserved → sold in one statement. reserved + sold doesn't change, so the quota CHECK holds
  @Modifying(flushAutomatically = true)
  @Query("UPDATE VERSIONED TicketStockEntity TS SET TS.reserved = TS.reserved - :quantity, "
      + "TS.sold = TS.sold + :quantity "
      + "WHERE TS.ticketTypeId = :ticketTypeId AND TS.reserved >= :quantity")
  int tryMarkSold(UUID ticketTypeId, int quantity);

}
