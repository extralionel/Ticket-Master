package io.moji.conference.catalogue.adapter.out.persistence;

import io.moji.conference.catalogue.adapter.out.persistence.entity.EventEntity;
import io.moji.conference.catalogue.adapter.out.persistence.mapper.EventEntityMapper;
import io.moji.conference.catalogue.adapter.out.persistence.repository.SpringDataEventRepository;
import io.moji.conference.catalogue.application.port.out.EventRepository;
import io.moji.conference.catalogue.domain.Event;
import io.moji.conference.catalogue.domain.EventStatus;
import io.moji.conference.catalogue.domain.id.EventId;
import io.moji.conference.catalogue.domain.id.VenueId;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class EventPersistenceAdapter implements EventRepository {

  private final SpringDataEventRepository repository;

  public EventPersistenceAdapter(SpringDataEventRepository repository) {
    this.repository = repository;
  }

  @Override
  public Event save(Event e) {
    EventEntity entity = repository.findById(e.id().value())
        .orElseGet(() -> new EventEntity(e.id().value()));
    EventEntityMapper.copyToEntity(e, entity);
    return EventEntityMapper.toDomain(repository.save(entity));
  }

  /**
   * I think this should be updated to avoid iterating
   * @param events
   * @return
   */
  @Override
  public List<Event> saveAll(List<Event> events) {
    return events.stream()
        .map(this::save)
        .toList();
  }

  @Override
  public List<Event> findAllUpcomingByVenueId(VenueId id, Instant now) {
    return repository.findAllUpcomingEventsByVenueId(id.value(), now, EventStatus.CANCELLED).stream()
        .map(EventEntityMapper::toDomain)
        .toList();
  }

  @Override
  @Transactional(readOnly = true)
  public Optional<Event> findById(EventId id) {
    return repository.findById(id.value()).map(EventEntityMapper::toDomain);
  }
}
