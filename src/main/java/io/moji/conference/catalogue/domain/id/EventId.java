package io.moji.conference.catalogue.domain.id;

import java.util.Objects;
import java.util.UUID;

public record EventId(UUID value) {

  public EventId {
    Objects.requireNonNull(value, "EventId must not be null");
  }

  /** New identity, created by the domain before anything is saved. */
  public static EventId newId() {
    return new EventId(UUID.randomUUID());
  }
}
