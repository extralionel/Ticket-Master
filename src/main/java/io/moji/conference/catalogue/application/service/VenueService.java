package io.moji.conference.catalogue.application.service;

import io.moji.conference.catalogue.adapter.in.web.dto.response.EventCancellationResponse;
import io.moji.conference.catalogue.application.exception.VenueNotFoundException;
import io.moji.conference.catalogue.application.port.in.command.CreateVenueCommand;
import io.moji.conference.catalogue.application.port.in.query.GetVenueQuery;
import io.moji.conference.catalogue.application.port.in.usecase.CancelUpcomingEventsUseCase;
import io.moji.conference.catalogue.application.port.in.usecase.CreateVenueUseCase;
import io.moji.conference.catalogue.application.port.out.EventRepository;
import io.moji.conference.catalogue.application.port.out.VenueRepository;
import io.moji.conference.catalogue.domain.Event;
import io.moji.conference.catalogue.domain.EventStatus;
import io.moji.conference.catalogue.domain.Venue;
import io.moji.conference.catalogue.domain.id.VenueId;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@Transactional
public class VenueService implements CreateVenueUseCase, GetVenueQuery,
    CancelUpcomingEventsUseCase {

  private final VenueRepository venueRepository;
  private final EventRepository eventRepository;

  public VenueService(VenueRepository venueRepository,
      EventRepository eventRepository) {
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
  public EventCancellationResponse cancel(VenueId id) {
    // Validate venueId exists or fail
    Venue venue = venueRepository.findById(id).orElseThrow(() -> new VenueNotFoundException(id));
    List<Event> events = eventRepository.findAllUpcomingByVenueId(id);
    events.forEach(e -> e.setStatus(EventStatus.CANCELLED));

    return new EventCancellationResponse(eventRepository.saveAll(events).size());
  }
}
