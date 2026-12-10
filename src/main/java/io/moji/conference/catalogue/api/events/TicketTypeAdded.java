package io.moji.conference.catalogue.api.events;

import java.util.UUID;
import org.springframework.modulith.events.Externalized;

/** Published when an organizer adds a ticket type to an event. Inventory creates the stock */
@Externalized("ticketflow.catalogue.v1::#{#this.eventId().toString()}")
public record TicketTypeAdded(UUID eventId, UUID ticketTypeId, int quota) {

}
