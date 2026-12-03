package io.moji.conference.catalogue.application.port.out;

import io.moji.conference.catalogue.domain.Venue;

public interface VenueRepository {
  Venue save(Venue v);
}
