package io.moji.conference.orders.domain.id;

import java.util.Objects;
import java.util.UUID;

public record BuyerId(UUID value) {

  public BuyerId {
    Objects.requireNonNull(value, "BuyerId must not be null");
  }
}
