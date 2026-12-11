package io.moji.conference.inventory.adapter.out.persistence;

import io.moji.conference.inventory.adapter.out.persistence.entity.TicketStockEntity;
import io.moji.conference.inventory.adapter.out.persistence.repository.SpringDataTicketStockRepository;
import io.moji.conference.inventory.application.port.out.TicketStockRepository;
import io.moji.conference.inventory.domain.TicketStock;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class TicketStockPersistenceAdapter implements TicketStockRepository {

  private final SpringDataTicketStockRepository repository;

  public TicketStockPersistenceAdapter(SpringDataTicketStockRepository repository) {
    this.repository = repository;
  }

  @Override
  public List<TicketStock> findAllById(Collection<UUID> ticketTypeIds) {
    return repository.findAllById(ticketTypeIds).stream()
        .map(TicketStockPersistenceAdapter::toDomain)
        .toList();
  }

  @Override
  public List<TicketStock> findAllByIdForUpdate(Collection<UUID> ticketTypeIds) {
    return repository.findAllByIdForUpdate(ticketTypeIds).stream()
        .map(TicketStockPersistenceAdapter::toDomain)
        .toList();
  }

  @Override
  public boolean tryReserve(UUID ticketTypeId, int quantity) {
    return repository.tryReserve(ticketTypeId, quantity) == 1;
  }

  @Override
  public boolean existsById(UUID ticketTypeId) {
    return repository.existsById(ticketTypeId);
  }

  // Within the service transaction, findById returns the entity already loaded by findAllById
  // (persistence context), so this does not query again. Hibernate writes the new absolute
  // values: "SET reserved = 1000", not "reserved + 2". That is what makes 3.1 lose updates
  @Override
  public void save(TicketStock stock) {
    TicketStockEntity entity = repository.findById(stock.ticketTypeId())
        .orElseGet(() -> new TicketStockEntity(stock.ticketTypeId(), stock.eventId(), stock.quota()));
    entity.updateCounters(stock.reserved(), stock.sold());
    repository.save(entity);
  }

  @Override
  public boolean tryRelease(UUID ticketTypeId, int quantity) {
    return repository.tryRelease(ticketTypeId, quantity) == 1;
  }

  @Override
  public boolean tryMarkSold(UUID ticketTypeId, int quantity) {
    return repository.tryMarkSold(ticketTypeId, quantity) == 1;
  }

  private static TicketStock toDomain(TicketStockEntity entity) {
    return TicketStock.reconstitute(entity.getId(), entity.getEventId(),
        entity.getQuota(), entity.getReserved(), entity.getSold());
  }
}
