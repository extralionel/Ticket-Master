package io.moji.conference.catalogue.adapter.out.persistence.mapper;

import io.moji.conference.catalogue.adapter.out.persistence.entity.EventEntity;
import io.moji.conference.catalogue.adapter.out.persistence.entity.TicketTypeEntity;
import io.moji.conference.catalogue.domain.Event;
import io.moji.conference.catalogue.domain.TicketType;
import io.moji.conference.catalogue.domain.id.EventId;
import io.moji.conference.catalogue.domain.id.OrganizerId;
import io.moji.conference.catalogue.domain.id.TicketTypeId;
import io.moji.conference.catalogue.domain.id.VenueId;
import io.moji.conference.catalogue.domain.model.Money;
import io.moji.conference.catalogue.domain.model.Quota;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

public class EventEntityMapper {

  public static Event toDomain(EventEntity entity) {
    List<TicketType> ticketTypes = entity.getTicketTypes().stream()
        .map(t -> TicketType.reconstitute(
            new TicketTypeId(t.getId()),
            t.getName(),
            new Money(t.getPrice()),
            new Quota(t.getQuota())))
        .toList();

    return Event.reconstitute(
        new EventId(entity.getId()),
        new VenueId(entity.getVenueId()),
        new OrganizerId(entity.getOrganizerId()),
        entity.getName(),
        entity.getDescription(),
        entity.getStartsAt(),
        entity.getStatus(),
        ticketTypes);
  }

  /** Copies the domain state onto a new or already managed entity. */
  public static void copyToEntity(Event event, EventEntity entity) {
    entity.setOrganizerId(event.organizerId().value());
    entity.update(
        event.venueId().value(),
        event.name(),
        event.description(),
        event.startsAt(),
        event.status());
    syncTicketTypes(event.ticketTypes(), entity);
  }

  private static void syncTicketTypes(List<TicketType> domainTypes, EventEntity entity) {
    Map<UUID, TicketTypeEntity> existing = entity.getTicketTypes().stream()
        .collect(Collectors.toMap(TicketTypeEntity::getId, Function.identity()));

    for (TicketType type : domainTypes) {
      TicketTypeEntity row = existing.get(type.id().value());
      if (row != null) {
        row.update(type.name(), type.price().amount(), type.quota().value());
      } else {
        entity.addTicketType(new TicketTypeEntity(
            type.id().value(), type.name(), type.price().amount(), type.quota().value()));
      }
    }

    Set<UUID> domainIds = domainTypes.stream()
        .map(type -> type.id().value())
        .collect(Collectors.toSet());
    existing.values().stream()
        .filter(row -> !domainIds.contains(row.getId()))
        .toList()
        .forEach(entity::removeTicketType);
  }
}
