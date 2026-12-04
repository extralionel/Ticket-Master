package io.moji.conference.catalogue.application.port.out;

import io.moji.conference.catalogue.domain.Venue;
import io.moji.conference.catalogue.domain.id.VenueId;
import java.util.Optional;

public interface VenueRepository {
  Venue save(Venue v);

  Optional<Venue> findById(VenueId id);
}
