package io.moji.conference.catalogue.application.service;

import io.moji.conference.catalogue.api.CatalogueApi;
import io.moji.conference.catalogue.api.TicketTypeInfo;
import io.moji.conference.catalogue.application.port.out.EventRepository;
import io.moji.conference.catalogue.domain.Event;
import io.moji.conference.catalogue.domain.TicketType;
import io.moji.conference.catalogue.domain.id.EventId;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class CatalogueApiService implements CatalogueApi {

  private final EventRepository events;
  private final Clock clock;

  CatalogueApiService(EventRepository events, Clock clock) {
    this.events = events;
    this.clock = clock;
  }

  @Override
  public Optional<TicketTypeInfo> findTicketType(UUID eventId, UUID ticketTypeId) {
    return findTicketTypes(eventId, Set.of(ticketTypeId)).stream().findFirst();
  }

  @Override
  public List<TicketTypeInfo> findTicketTypes(UUID eventId, Set<UUID> ticketTypeIds) {
    Instant now = Instant.now(clock);
    return events.findById(new EventId(eventId))
        .map(event -> event.ticketTypes().stream()
            .filter(ticketType -> ticketTypeIds.contains(ticketType.id().value()))
            .map(ticketType -> toInfo(event, ticketType, now))
            .toList())
        .orElse(List.of());
  }

  private static TicketTypeInfo toInfo(Event event, TicketType ticketType, Instant now) {
    return new TicketTypeInfo(
        event.id().value(),
        event.name(),
        event.startsAt(),
        event.isOnSale(now),
        ticketType.id().value(),
        ticketType.name(),
        ticketType.price().amount(),
        ticketType.quota().value());
  }
}