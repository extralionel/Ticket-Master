package io.moji.conference.catalogue.adapter.out.persistence;

import io.moji.conference.catalogue.adapter.out.persistence.entity.VenueEntity;
import io.moji.conference.catalogue.adapter.out.persistence.mapper.VenueEntityMapper;
import io.moji.conference.catalogue.adapter.out.persistence.repository.SpringDataVenueRepository;
import io.moji.conference.catalogue.application.port.out.VenueRepository;
import io.moji.conference.catalogue.domain.Venue;
import io.moji.conference.catalogue.domain.id.VenueId;
import java.util.Optional;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class VenuePersistenceAdapter implements VenueRepository {

  private final SpringDataVenueRepository repository;

  public VenuePersistenceAdapter(SpringDataVenueRepository repository) {
    this.repository = repository;
  }

  @Override
  @Transactional
  public Venue save(Venue venue) {
    VenueEntity entity = repository.findById(venue.id().value())
        .orElseGet(() -> new VenueEntity(
            venue.id().value(), venue.name(), venue.city(), venue.capacity()));
    VenueEntityMapper.copyToEntity(venue, entity);
    return VenueEntityMapper.toDomain(repository.save(entity));
  }

  @Override
  @Transactional(readOnly = true)
  public Optional<Venue> findById(VenueId id) {
    return repository.findById(id.value()).map(VenueEntityMapper::toDomain);
  }
}
