package io.moji.conference.catalogue.application.service;

import io.moji.conference.catalogue.api.events.EventCancelled;
import io.moji.conference.catalogue.api.events.TicketTypeAdded;
import io.moji.conference.catalogue.application.exception.EventAccessDeniedException;
import io.moji.conference.catalogue.application.exception.EventNotFoundException;
import io.moji.conference.catalogue.application.exception.VenueNotFoundException;
import io.moji.conference.catalogue.application.port.in.command.Actor;
import io.moji.conference.catalogue.application.port.in.command.AddTicketTypeCommand;
import io.moji.conference.catalogue.application.port.in.command.CreateEventCommand;
import io.moji.conference.catalogue.application.port.in.query.GetEventQuery;
import io.moji.conference.catalogue.application.port.in.usecase.AddTicketTypeUseCase;
import io.moji.conference.catalogue.application.port.in.usecase.CancelEventUseCase;
import io.moji.conference.catalogue.application.port.in.usecase.CreateEventUseCase;
import io.moji.conference.catalogue.application.port.in.usecase.PublishEventUseCase;
import io.moji.conference.catalogue.application.port.out.CatalogueEventPublisher;
import io.moji.conference.catalogue.application.port.out.EventRepository;
import io.moji.conference.catalogue.application.port.out.VenueRepository;
import io.moji.conference.catalogue.domain.Event;
import io.moji.conference.catalogue.domain.TicketType;
import io.moji.conference.catalogue.domain.Venue;
import io.moji.conference.catalogue.domain.id.EventId;
import io.moji.conference.catalogue.domain.id.OrganizerId;
import java.time.Clock;
import java.time.Instant;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class EventService implements CreateEventUseCase, AddTicketTypeUseCase, PublishEventUseCase,
    CancelEventUseCase, GetEventQuery {

  private final Clock clock;
  private final CatalogueEventPublisher eventPublisher;
  private final EventRepository eventRepository;
  private final VenueRepository venueRepository;

  public EventService(Clock clock, CatalogueEventPublisher eventPublisher,
      EventRepository eventRepository, VenueRepository venueRepository) {
    this.clock = clock;
    this.eventPublisher = eventPublisher;
    this.eventRepository = eventRepository;
    this.venueRepository = venueRepository;
  }

  @Override
  @Transactional(readOnly = true)
  public Event getEvent(EventId id) {
    return load(id);
  }

  @Override
  public TicketType addTicketType(AddTicketTypeCommand command) {
    Event event = loadManageable(command.eventId(), command.actor());
    TicketType ticketType = event.addTicketType(command.name(), command.price(), command.quota());
    eventRepository.save(event);
    eventPublisher.publish(new TicketTypeAdded(command.eventId().value(), ticketType.id().value(),
        command.quota().value()));
    return ticketType;
  }

  @Override
  public Event cancel(EventId id, Actor actor) {
    Event event = loadManageable(id, actor);
    event.cancel();
    Event save = eventRepository.save(event);
    eventPublisher.publish(new EventCancelled(id.value(), Instant.now(clock)));
    return save;
  }

  @Override
  public Event createEvent(CreateEventCommand command) {
    // Validate the venue event exists before creating an event
    Venue venue = venueRepository.findById(command.venueId())
        .orElseThrow(() -> new VenueNotFoundException(command.venueId()));

    Event event = Event.create(command.organizerId(), command.venueId(), command.name(),
        command.description(), command.startsAt());
    return eventRepository.save(event);
  }

  @Override
  public Event publishEvent(EventId id, Actor actor) {
    Event event = loadManageable(id, actor);
    event.publish();
    return eventRepository.save(event);
  }

  private Event load(EventId id) {
    return eventRepository.findById(id).orElseThrow(() -> new EventNotFoundException(id));
  }

  private Event loadManageable(EventId id, Actor actor) {
    Event event = load(id);
    if (!actor.admin() && !event.isOrganizedBy(new OrganizerId(actor.userId()))) {
      throw new EventAccessDeniedException(id);
    }

    return event;
  }
}
