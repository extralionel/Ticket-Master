package io.moji.conference.orders.application.port.out;

import io.moji.conference.orders.domain.Order;
import io.moji.conference.orders.domain.id.OrderId;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrderRepository {
  Order save(Order order);
  Optional<Order> findById(OrderId id);

  /** Orders of the event that can still be cancelled (Pending or Reserved). */
  List<Order> findCancellableByEventId(UUID eventId);
}