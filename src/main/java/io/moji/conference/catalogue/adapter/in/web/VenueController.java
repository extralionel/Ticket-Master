package io.moji.conference.catalogue.adapter.in.web;

import io.moji.conference.catalogue.adapter.in.web.dto.request.CreateVenueRequest;
import io.moji.conference.catalogue.adapter.in.web.dto.response.EventCancellationResponse;
import io.moji.conference.catalogue.adapter.in.web.dto.response.VenueResponse;
import io.moji.conference.catalogue.application.port.in.query.GetVenueQuery;
import io.moji.conference.catalogue.application.port.in.usecase.CancelUpcomingEventsUseCase;
import io.moji.conference.catalogue.application.port.in.usecase.CreateVenueUseCase;
import io.moji.conference.catalogue.domain.Venue;
import io.moji.conference.catalogue.domain.id.VenueId;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

@RestController
@RequestMapping("/api/venues")
public class VenueController {

  private final CancelUpcomingEventsUseCase cancelUpcomingEventsUseCase;
  private final CreateVenueUseCase createVenueUseCase;
  private final GetVenueQuery getVenueQuery;

  public VenueController(CancelUpcomingEventsUseCase cancelUpcomingEventsUseCase,
      CreateVenueUseCase createVenueUseCase, GetVenueQuery getVenueQuery) {
    this.cancelUpcomingEventsUseCase = cancelUpcomingEventsUseCase;
    this.createVenueUseCase = createVenueUseCase;
    this.getVenueQuery = getVenueQuery;
  }

  @PostMapping("/{venueId}/cancel-upcoming-events")
  public ResponseEntity<EventCancellationResponse> cancel(@PathVariable UUID venueId) {
    return ResponseEntity.ok(new EventCancellationResponse(
        cancelUpcomingEventsUseCase.cancel(new VenueId(venueId))));
  }

  @PostMapping
  public ResponseEntity<VenueResponse> create(@Valid @RequestBody CreateVenueRequest request, UriComponentsBuilder builder) {
    Venue venue = createVenueUseCase.create(request.toCommand());
    URI location = builder.path("/api/venues/{id}").buildAndExpand(venue.id().value()).toUri();
    return ResponseEntity.created(location).body(VenueResponse.from(venue));
  }

  @GetMapping("/{id}")
  public VenueResponse get(@PathVariable UUID id) {
    return VenueResponse.from(getVenueQuery.getVenue(new VenueId(id)));
  }
}
