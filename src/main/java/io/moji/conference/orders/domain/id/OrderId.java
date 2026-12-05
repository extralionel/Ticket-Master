package io.moji.conference.orders.domain.id;

import java.util.Objects;
import java.util.UUID;

public record OrderId(UUID value) {

  public OrderId {
    Objects.requireNonNull(value, "OrderId must not be null");
  }

  public static OrderId newId() {
    return new OrderId(UUID.randomUUID());
  }
}
