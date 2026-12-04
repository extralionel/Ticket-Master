package io.moji.conference.catalogue.application.service;

import io.moji.conference.catalogue.application.exception.VenueNotFoundException;
import io.moji.conference.catalogue.application.port.in.command.CreateVenueCommand;
import io.moji.conference.catalogue.application.port.in.query.GetVenueQuery;
import io.moji.conference.catalogue.application.port.in.usecase.CreateVenueUseCase;
import io.moji.conference.catalogue.application.port.out.VenueRepository;
import io.moji.conference.catalogue.domain.Venue;
import io.moji.conference.catalogue.domain.id.VenueId;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@Transactional
public class VenueService implements CreateVenueUseCase, GetVenueQuery {

  private final VenueRepository repository;

  public VenueService(VenueRepository repository) {
    this.repository = repository;
  }

  @Override
  @Transactional(readOnly = true)
  public Venue getVenue(VenueId id) {
    return repository.findById(id).orElseThrow(() -> new VenueNotFoundException(id));
  }

  @Override
  public Venue create(CreateVenueCommand command) {
    Venue venue = Venue.create(command.name(), command.city(), command.capacity());
    return repository.save(venue);
  }
}
