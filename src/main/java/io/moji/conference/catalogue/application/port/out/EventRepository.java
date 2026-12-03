package io.moji.conference.catalogue.application.port.out;

import io.moji.conference.catalogue.domain.Event;

public interface EventRepository {
  Event save(Event e);
}
