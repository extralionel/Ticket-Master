package io.moji.conference.catalogue.adapter.in.web.dto.response;

import io.moji.conference.catalogue.domain.Event;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record EventResponse(
    UUID id,
    UUID venueId,
    String name,
    String description,
    Instant startsAt,
    String status,
    List<TicketTypeResponse> ticketTypes) {

  public static EventResponse from(Event event) {
    return new EventResponse(
        event.id().value(),
        event.venueId().value(),
        event.name(),
        event.description(),
        event.startsAt(),
        event.status().name(),
        event.ticketTypes().stream().map(TicketTypeResponse::from).toList());
  }
}
