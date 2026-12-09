package io.moji.conference.orders.adapter.out.persistence.repository;

import io.moji.conference.orders.adapter.out.persistence.entity.OrderEntity;
import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface SpringDataOrderRepository extends JpaRepository<OrderEntity, UUID> {

  @Override
  @EntityGraph(attributePaths = "lines")
  Optional<OrderEntity> findById(UUID id);

  @EntityGraph(attributePaths = "lines")
  List<OrderEntity> findByEventIdAndStatusIn(UUID eventId, Collection<String> statuses);

  // FOR UPDATE SKIP LOCKED: each instance locks its own batch and skips the rows another
  // instance (or the EventCancelled listener) already holds. Work is split with no coordination.
  // Native SQL: SKIP LOCKED is PostgreSQL syntax, and LIMIT keeps every batch bounded
  @Query(value = """
      SELECT id FROM orders
      WHERE status = 'RESERVED' AND reserved_until < :now
      ORDER BY reserved_until
      LIMIT :limit
      FOR UPDATE SKIP LOCKED
      """, nativeQuery = true)
  List<UUID> lockOverdueReservationIds(Instant now, int limit);

  @EntityGraph(attributePaths = "lines")
  List<OrderEntity> findByIdIn(Collection<UUID> ids);

  List<OrderEntity> findByBuyerIdOrderByCreatedAtDesc(UUID buyerId, Limit limit);
}
