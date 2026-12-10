package io.moji.conference.orders.application.port.out;

import io.moji.conference.orders.api.events.OrderCancelled;
import io.moji.conference.orders.api.events.OrderExpired;
import io.moji.conference.orders.api.events.OrderPlaced;

public interface OrderEventPublisher {
  void publish(OrderPlaced event);
  void publish(OrderCancelled event);
  void publish(OrderExpired event);
}
