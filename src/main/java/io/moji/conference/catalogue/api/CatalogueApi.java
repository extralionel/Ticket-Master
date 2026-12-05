package io.moji.conference.catalogue.api;

import java.util.Optional;
import java.util.UUID;
import org.springframework.modulith.NamedInterface;

@NamedInterface("api")
public interface CatalogueApi {
  Optional<TicketTypeInfo> findTicketType(UUID eventId, UUID ticketTypeId);
}
