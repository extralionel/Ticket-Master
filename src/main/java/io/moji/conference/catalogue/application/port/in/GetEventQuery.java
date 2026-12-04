package io.moji.conference.catalogue.application.port.in;

import io.moji.conference.catalogue.domain.Event;
import io.moji.conference.catalogue.domain.id.EventId;

public interface GetEventQuery {
  Event getEvent(EventId id);
}
