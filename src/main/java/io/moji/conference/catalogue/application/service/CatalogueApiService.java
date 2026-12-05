package io.moji.conference.catalogue.application.service;

import io.moji.conference.catalogue.api.CatalogueApi;
import io.moji.conference.catalogue.api.TicketTypeInfo;
import io.moji.conference.catalogue.application.port.out.EventRepository;
import io.moji.conference.catalogue.domain.id.EventId;
import java.time.Clock;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
class CatalogueApiService implements CatalogueApi {

  private final EventRepository events;
  private final Clock clock;

  CatalogueApiService(EventRepository events, Clock clock) {
    this.events = events;
    this.clock = clock;
  }

  @Override
  public Optional<TicketTypeInfo> findTicketType(UUID eventId, UUID ticketTypeId) {
    Instant now = Instant.now(clock);
    return events.findById(new EventId(eventId))
        .flatMap(event -> event.ticketTypes().stream()
            .filter(ticketType -> ticketType.id().value().equals(ticketTypeId))
            .findFirst()
            .map(ticketType -> new TicketTypeInfo(
                event.id().value(),
                event.name(),
                event.startsAt(),
                event.isOnSale(now),
                ticketType.id().value(),
                ticketType.name(),
                ticketType.price().amount(),
                ticketType.quota().value())));
  }
}