package io.moji.conference.catalogue.application.port.in;

import io.moji.conference.catalogue.domain.Venue;
import io.moji.conference.catalogue.domain.id.VenueId;

public interface GetVenueQuery {
  Venue getVenue(VenueId id);
}
