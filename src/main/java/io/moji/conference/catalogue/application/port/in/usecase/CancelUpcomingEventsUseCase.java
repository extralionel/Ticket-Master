package io.moji.conference.catalogue.application.port.in.usecase;

import io.moji.conference.catalogue.adapter.in.web.dto.response.EventCancellationResponse;
import io.moji.conference.catalogue.domain.id.VenueId;

public interface CancelUpcomingEventsUseCase {
  EventCancellationResponse cancel(VenueId id);

}
