package io.moji.conference.catalogue.api;

import java.util.Optional;
import java.util.UUID;

public interface CatalogueApi {

  Optional<TicketTypeInfo> findTicketType(UUID eventId, UUID ticketTypeId);

}
