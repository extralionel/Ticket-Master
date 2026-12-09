package io.moji.conference.catalogue.application.port.in.command;

import java.util.Objects;
import java.util.UUID;

/**
 * Who is asking, in catalogue's own terms. The web adapter builds it from the JWT, so the
 * application layer never depends on Spring Security.
 */
public record Actor(UUID userId, boolean admin) {
  public Actor {
    Objects.requireNonNull(userId, "userId must not be null");
  }
}
