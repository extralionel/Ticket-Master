package io.moji.conference.orders.application.port.out;

import io.moji.conference.orders.domain.model.Money;
import java.util.UUID;

/** What orders needs to know to sell a ticket type. Orders' own terms, not the catalogue's. */
public record TicketOffer(UUID ticketTypeId, String name, Money unitPrice, boolean onSale) {
}