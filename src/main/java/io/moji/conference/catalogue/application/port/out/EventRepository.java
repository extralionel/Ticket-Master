package io.moji.conference.catalogue.application.port.out;

import io.moji.conference.catalogue.domain.Event;
import io.moji.conference.catalogue.domain.id.EventId;
import java.util.Optional;

public interface EventRepository {
  Event save(Event e);

  Optional<Event> findById(EventId id);
}
