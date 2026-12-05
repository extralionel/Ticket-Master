package io.moji.conference.orders.domain;

import io.moji.conference.catalogue.domain.id.EventId;
import io.moji.conference.orders.domain.id.OrderId;

public record Order() {

  private final OrderId id;
  private final EventId eventId;
  private OrderStatus status;
  private final boolean confirmed;
  private

}
