package io.moji.conference.catalogue.adapter.out.persistence;

import io.moji.conference.catalogue.adapter.out.persistence.entity.EventEntity;
import io.moji.conference.catalogue.adapter.out.persistence.mapper.EventEntityMapper;
import io.moji.conference.catalogue.adapter.out.persistence.repository.SpringDataEventRepository;
import io.moji.conference.catalogue.application.port.out.EventRepository;
import io.moji.conference.catalogue.domain.Event;
import io.moji.conference.catalogue.domain.id.EventId;
import java.util.Optional;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class EventPersistanceAdapter implements EventRepository {

  private final SpringDataEventRepository repository;

  public EventPersistanceAdapter(SpringDataEventRepository repository) {
    this.repository = repository;
  }

  @Override
  public Event save(Event e) {
    EventEntity entity = repository.findById(e.id().value())
        .orElseGet(() -> new EventEntity(e.id().value()));
    EventEntityMapper.copyToEntity(e, entity);
    return EventEntityMapper.toDomain(repository.save(entity));
  }

  @Override
  @Transactional(readOnly = true)
  public Optional<Event> findById(EventId id) {
    return repository.findById(id.value()).map(EventEntityMapper::toDomain);
  }
}
