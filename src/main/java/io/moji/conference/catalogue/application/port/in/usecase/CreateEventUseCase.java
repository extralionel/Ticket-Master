package io.moji.conference.catalogue.application.port.in.usecase;

import io.moji.conference.catalogue.application.port.in.command.CreateEventCommand;
import io.moji.conference.catalogue.domain.Event;

public interface CreateEventUseCase {
  Event createEvent(CreateEventCommand command);
}
