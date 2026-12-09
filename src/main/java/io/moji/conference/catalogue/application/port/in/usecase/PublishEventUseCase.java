package io.moji.conference.catalogue.application.port.in.usecase;

import io.moji.conference.catalogue.application.port.in.command.Actor;
import io.moji.conference.catalogue.domain.Event;
import io.moji.conference.catalogue.domain.id.EventId;

public interface PublishEventUseCase {
  Event publishEvent(EventId id, Actor actor);
}
