package io.moji.conference.catalogue.adapter.out.persistence.repository;

import io.moji.conference.catalogue.adapter.out.persistence.entity.EventEntity;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface SpringDataEventRepository extends JpaRepository<EventEntity, UUID> {

  @Query("SELECT E FROM EventEntity E WHERE E.venueId = :venueId AND E.startsAt > :time")
  List<EventEntity> findAllUpcomingEventsByVenueId(UUID venueId, Instant time);

}
