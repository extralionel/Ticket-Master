package io.moji.conference.catalogue.domain.id;

import java.util.Objects;
import java.util.UUID;

public record VenueId(UUID value) {

  public VenueId {
    Objects.requireNonNull(value, "VenueId must not be null");
  }

  /** New identity, created by the domain before anything is saved. */
  public static VenueId newId() {
    return new VenueId(UUID.randomUUID());
  }
}