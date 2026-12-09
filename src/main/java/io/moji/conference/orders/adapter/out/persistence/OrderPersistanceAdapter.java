package io.moji.conference.orders.adapter.out.persistence;

import io.moji.conference.orders.adapter.out.persistence.entity.OrderEntity;
import io.moji.conference.orders.adapter.out.persistence.mapper.OrderEntityMapper;
import io.moji.conference.orders.adapter.out.persistence.repository.SpringDataOrderRepository;
import io.moji.conference.orders.application.port.out.OrderRepository;
import io.moji.conference.orders.domain.Order;
import io.moji.conference.orders.domain.id.BuyerId;
import io.moji.conference.orders.domain.id.OrderId;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class OrderPersistanceAdapter implements OrderRepository {
  private static final List<String> CANCELLABLE_STATUSES = List.of("PENDING", "RESERVED");

  private final SpringDataOrderRepository repository;

  public OrderPersistanceAdapter(SpringDataOrderRepository repository) {
    this.repository = repository;
  }

  @Override
  @Transactional
  public Order save(Order order) {
    OrderEntity entity = repository.findById(order.getId().value())
        .map(existing -> {
          OrderEntityMapper.copyState(order, existing);
          return existing;
        })
        .orElseGet(() -> OrderEntityMapper.toNewEntity(order));
    return OrderEntityMapper.toDomain(repository.save(entity));
  }

  @Override
  @Transactional(readOnly = true)
  public Optional<Order> findById(OrderId id) {
    return repository.findById(id.value()).map(OrderEntityMapper::toDomain);
  }

  @Override
  @Transactional(readOnly = true)
  public List<Order> findCancellableByEventId(UUID eventId) {
    return repository.findByEventIdAndStatusIn(eventId, CANCELLABLE_STATUSES).stream()
        .map(OrderEntityMapper::toDomain)
        .toList();
  }

  @Override
  public List<Order> lockOverdueReservations(Instant now, int limit) {
    List<UUID> ids = repository.lockOverdueReservationIds(now, limit);
    if (ids.isEmpty()) {
      return List.of();
    }

    return repository.findByIdIn(ids).stream()
        .map(OrderEntityMapper::toDomain)
        .toList();
  }

  @Override
  @Transactional(readOnly = true)
  public List<Order> findByBuyer(BuyerId buyerId, int limit) {
    return repository.findByBuyerIdOrderByCreatedAtDesc(buyerId.value(), Limit.of(limit)).stream()
        .map(OrderEntityMapper::toDomain)
        .toList();
  }
}
