package io.moji.conference.catalogue.adapter.in.web;

import io.moji.conference.catalogue.adapter.in.web.dto.request.AddTicketTypeRequest;
import io.moji.conference.catalogue.adapter.in.web.dto.request.CreateEventRequest;
import io.moji.conference.catalogue.adapter.in.web.dto.response.EventResponse;
import io.moji.conference.catalogue.adapter.in.web.dto.response.TicketTypeResponse;
import io.moji.conference.catalogue.application.port.in.query.EventSearchCriteria;
import io.moji.conference.catalogue.application.port.in.query.GetEventQuery;
import io.moji.conference.catalogue.application.port.in.query.SearchEventQuery;
import io.moji.conference.catalogue.application.port.in.usecase.AddTicketTypeUseCase;
import io.moji.conference.catalogue.application.port.in.usecase.CancelEventUseCase;
import io.moji.conference.catalogue.application.port.in.usecase.CreateEventUseCase;
import io.moji.conference.catalogue.application.port.in.usecase.PublishEventUseCase;
import io.moji.conference.catalogue.domain.Event;
import io.moji.conference.catalogue.domain.EventStatus;
import io.moji.conference.catalogue.domain.TicketType;
import io.moji.conference.catalogue.domain.id.EventId;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

@RestController
@RequestMapping("/api/events")
public class EventController {

  private final CreateEventUseCase createEvent;
  private final AddTicketTypeUseCase addTicketType;
  private final PublishEventUseCase publishEvent;
  private final CancelEventUseCase cancelEvent;
  private final GetEventQuery getEvent;
  private final SearchEventQuery searchEventQuery;

  public EventController(CreateEventUseCase createEvent, AddTicketTypeUseCase addTicketType,
      PublishEventUseCase publishEvent, CancelEventUseCase cancelEvent, GetEventQuery getEvent,
      SearchEventQuery searchEventQuery) {
    this.createEvent = createEvent;
    this.addTicketType = addTicketType;
    this.publishEvent = publishEvent;
    this.cancelEvent = cancelEvent;
    this.getEvent = getEvent;
    this.searchEventQuery = searchEventQuery;
  }

  @PostMapping
  ResponseEntity<EventResponse> create(@Valid @RequestBody CreateEventRequest request,
      UriComponentsBuilder uriBuilder) {
    Event event = createEvent.createEvent(request.toCommand());
    URI location = uriBuilder.path("/api/events/{id}").buildAndExpand(event.id().value()).toUri();
    return ResponseEntity.created(location).body(EventResponse.from(event));
  }

  @GetMapping("/{id}")
  EventResponse get(@PathVariable UUID id) {
    return EventResponse.from(getEvent.getEvent(new EventId(id)));
  }

  @GetMapping("/search")
  ResponseEntity<?> searchEvents(
      @RequestParam(name = "city", required = false) String city,
      @RequestParam(name = "status", defaultValue = "PUBLISHED", required = false) EventStatus status,
      @RequestParam(name = "offset", defaultValue = "10") int offset,
      @RequestParam(name = "size", defaultValue = "10") int limit,
      @RequestParam(name = "page", defaultValue = "1") int page
  ) {
    searchEventQuery.find();
    return ResponseEntity.ok().build();
  }

  @PostMapping("/{id}/ticket-types")
  ResponseEntity<TicketTypeResponse> addTicketType(@PathVariable UUID id,
      @Valid @RequestBody AddTicketTypeRequest request) {
    TicketType ticketType = addTicketType.addTicketType(request.toCommand(id));
    return ResponseEntity.status(HttpStatus.CREATED).body(TicketTypeResponse.from(ticketType));
  }

  // State transitions as actions: "publish" is not a field the client may set freely
  @PostMapping("/{id}/publish")
  EventResponse publish(@PathVariable UUID id) {
    return EventResponse.from(publishEvent.publishEvent(new EventId(id)));
  }

  @PostMapping("/{id}/cancel")
  EventResponse cancel(@PathVariable UUID id) {
    return EventResponse.from(cancelEvent.cancel(new EventId(id)));
  }
}
