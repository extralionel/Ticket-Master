package io.moji.conference.orders.adapter.out.persistence.repository;

import io.moji.conference.orders.adapter.out.persistence.entity.OrderEntity;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SpringDataOrderRepository extends JpaRepository<OrderEntity, UUID> {

  @Override
  @EntityGraph(attributePaths = "lines")
  Optional<OrderEntity> findById(UUID id);

  @EntityGraph(attributePaths = "lines")
  List<OrderEntity> findByEventIdAndStatusIn(UUID eventId, Collection<String> statuses);

}
