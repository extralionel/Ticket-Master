package io.moji.conference.catalogue.application.port.in.usecase;

import io.moji.conference.catalogue.application.port.in.CreateEventCommand;
import io.moji.conference.catalogue.domain.Event;
import io.moji.conference.catalogue.domain.id.EventId;

public interface CancelEventUseCase {
  Event cancel(EventId id);
}
