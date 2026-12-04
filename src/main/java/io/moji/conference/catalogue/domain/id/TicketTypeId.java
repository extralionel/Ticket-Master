package io.moji.conference.catalogue.domain.id;

import java.util.Objects;
import java.util.UUID;

public record TicketTypeId(UUID value) {

  public TicketTypeId {
    Objects.requireNonNull(value, "TicketTypeId must not be null");
  }

  /** New identity, created by the domain before anything is saved. */
  public static TicketTypeId newId() {
    return new TicketTypeId(UUID.randomUUID());
  }
}
