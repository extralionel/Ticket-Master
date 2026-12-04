package io.moji.conference.catalogue.application.port.in.usecase;

import io.moji.conference.catalogue.application.port.in.CreateVenueCommand;
import io.moji.conference.catalogue.domain.Venue;

public interface CreateVenueUseCase {
  Venue create(CreateVenueCommand command);
}
