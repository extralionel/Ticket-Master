package io.moji.conference.catalogue.domain;

import java.util.Objects;
import java.util.UUID;

public record EventId(UUID uuid) {


  // Is this correct? What if we create a new one from scratch not yet saved in DB.
  public EventId(UUID uuid) {
    Objects.requireNonNull(uuid, "EventId must not be null");
    this.uuid = uuid;
  }
}
