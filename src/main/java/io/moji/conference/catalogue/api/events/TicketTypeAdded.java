package io.moji.conference.catalogue.api.events;

import java.util.UUID;

/** Published when an organizer adds a ticket type to an event. Inventory creates the stock */
public record TicketTypeAdded(UUID eventId, UUID ticketTypeId, int quota) {

}
