package io.moji.conference.payments.domain;

import java.util.Objects;

/** What the gateway answered. Transient failures are exceptions, not results. */
public sealed interface ChargeResult {

  record Approved(String reference) implements ChargeResult {
    public Approved {
      if (reference == null || reference.isBlank()) {
        throw new IllegalArgumentException("Approved charge needs a gateway reference");
      }
    }
  }

  record Declined(String reason) implements ChargeResult {
    public Declined {
      Objects.requireNonNull(reason, "Declined charge needs a reason");
    }
  }
}