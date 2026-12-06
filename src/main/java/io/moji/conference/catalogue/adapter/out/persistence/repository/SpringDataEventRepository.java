package io.moji.conference.catalogue.adapter.out.persistence.repository;

import io.moji.conference.catalogue.adapter.out.persistence.entity.EventEntity;
import io.moji.conference.catalogue.domain.EventStatus;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface SpringDataEventRepository extends JpaRepository<EventEntity, UUID> {

  @EntityGraph(attributePaths = "ticketTypes")
  @Query("SELECT E FROM EventEntity E WHERE E.venueId = :venueId AND E.startsAt > :time AND E.status <> :excluded")
  List<EventEntity> findAllUpcomingEventsByVenueId(UUID venueId, Instant time, EventStatus excluded);

  @Override
  @EntityGraph(attributePaths = "ticketTypes")
  Optional<EventEntity> findById(UUID uuid);
}
