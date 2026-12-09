package io.moji.conference.catalogue.domain.id;

import java.util.Objects;
import java.util.UUID;

public record OrganizerId(UUID value) {

  public OrganizerId {
    Objects.requireNonNull(value, "OrganizerId must not be null");
  }

  /** New identity, created by the domain before anything is saved. */
  public static OrganizerId newId() {
    return new OrganizerId(UUID.randomUUID());
  }
}
