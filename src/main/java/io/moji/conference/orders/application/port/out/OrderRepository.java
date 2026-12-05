package io.moji.conference.orders.application.port.out;

import io.moji.conference.orders.domain.Order;
import io.moji.conference.orders.domain.id.OrderId;
import java.util.Optional;

public interface OrderRepository {
  Order save(Order order);
  Optional<Order> findById(OrderId id);
}
