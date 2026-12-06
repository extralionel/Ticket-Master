package io.moji.conference.catalogue.api;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface CatalogueApi {
  Optional<TicketTypeInfo> findTicketType(UUID eventId, UUID ticketTypeId);

  List<TicketTypeInfo> findTicketTypes(UUID eventId, Set<UUID> ticketTypeIds);
}
