package io.moji.conference.orders.application.port.out;

import io.moji.conference.orders.domain.Order;
import io.moji.conference.orders.domain.id.BuyerId;
import io.moji.conference.orders.domain.id.OrderId;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrderRepository {
  Order save(Order order);
  Optional<Order> findById(OrderId id);

  /** Orders of the event that can still be cancelled (Pending or Reserved). */
  List<Order> findCancellableByEventId(UUID eventId);

  /**
   * Reserved orders whose reservation has passed, at most {@code limit}, locked until the
   * transaction ends. Rows locked by someone else are skipped, not waited for.
   */
  List<Order> lockOverdueReservations(Instant now, int limit);

  List<Order> findByBuyer(BuyerId buyerId, int limit);
}