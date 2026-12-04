package io.moji.conference.catalogue.application.exception;

import io.moji.conference.catalogue.domain.id.VenueId;

public class VenueNotFoundException extends RuntimeException {

  public VenueNotFoundException(VenueId id) {
    super("Venue not found: " + id.value());
  }
}
