package io.moji.conference.catalogue.application.port.out;

import io.moji.conference.catalogue.domain.Event;
import io.moji.conference.catalogue.domain.id.EventId;
import io.moji.conference.catalogue.domain.id.VenueId;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface EventRepository {
  Event save(Event e);
  List<Event> saveAll(List<Event> events);
  List<Event> findAllUpcomingByVenueId(VenueId id, Instant now);
  Optional<Event> findById(EventId id);
}
