package io.moji.conference.catalogue.application.port.in.usecase;

import io.moji.conference.catalogue.domain.id.VenueId;

public interface CancelUpcomingEventsUseCase {
  int cancel(VenueId id);

}
