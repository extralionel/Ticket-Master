package io.moji.conference.catalogue.application.service;

import io.moji.conference.catalogue.adapter.in.web.dto.response.EventCancellationResponse;
import io.moji.conference.catalogue.api.events.EventCancelled;
import io.moji.conference.catalogue.application.exception.VenueNotFoundException;
import io.moji.conference.catalogue.application.port.in.command.CreateVenueCommand;
import io.moji.conference.catalogue.application.port.in.query.GetVenueQuery;
import io.moji.conference.catalogue.application.port.in.usecase.CancelUpcomingEventsUseCase;
import io.moji.conference.catalogue.application.port.in.usecase.CreateVenueUseCase;
import io.moji.conference.catalogue.application.port.out.CatalogueEventPublisher;
import io.moji.conference.catalogue.application.port.out.EventRepository;
import io.moji.conference.catalogue.application.port.out.VenueRepository;
import io.moji.conference.catalogue.domain.Event;
import io.moji.conference.catalogue.domain.EventStatus;
import io.moji.conference.catalogue.domain.Venue;
import io.moji.conference.catalogue.domain.id.VenueId;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@Transactional
public class VenueService implements CreateVenueUseCase, GetVenueQuery,
    CancelUpcomingEventsUseCase {

  private final Clock clock;
  private final CatalogueEventPublisher publisher;
  private final VenueRepository venueRepository;
  private final EventRepository eventRepository;

  public VenueService(Clock clock, CatalogueEventPublisher publisher,
      VenueRepository venueRepository, EventRepository eventRepository) {
    this.clock = clock;
    this.publisher = publisher;
    this.venueRepository = venueRepository;
    this.eventRepository = eventRepository;
  }

  @Override
  @Transactional(readOnly = true)
  public Venue getVenue(VenueId id) {
    return venueRepository.findById(id).orElseThrow(() -> new VenueNotFoundException(id));
  }

  @Override
  public Venue create(CreateVenueCommand command) {
    Venue venue = Venue.create(command.name(), command.city(), command.capacity());
    return venueRepository.save(venue);
  }

  @Override
  public int cancel(VenueId id) {
    // Validate venueId exists or fail
    Venue venue = venueRepository.findById(id).orElseThrow(() -> new VenueNotFoundException(id));
    List<Event> events = eventRepository.findAllUpcomingByVenueId(id, Instant.now(clock));
    eventRepository.saveAll(events);

    events.forEach(event -> {
      event.cancel();
      publisher.publish(new EventCancelled(event.id().value(), Instant.now(clock)));
    });

    return events.size();
  }
}
