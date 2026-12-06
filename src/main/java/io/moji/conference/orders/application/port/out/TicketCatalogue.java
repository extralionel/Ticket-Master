package io.moji.conference.orders.application.port.out;

import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Where orders gets its ticket offers from. Today an in-process adapter over CatalogueApi;
 */
public interface TicketCatalogue {
  List<TicketOffer> findOffers(UUID eventId, Set<UUID> ticketTypeIds);
}