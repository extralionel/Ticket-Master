package io.moji.conference.catalogue.api;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * What other modules may know about a ticket type. Plain types only: never domain classes,
 * so the catalogue can change its model without breaking anyone.
 *
 * @param onSale decided by the catalogue: the event is published and has not started yet
 */
public record TicketTypeInfo(
    UUID eventId,
    String eventName,
    Instant eventStartsAt,
    boolean onSale,
    UUID ticketTypeId,
    String ticketTypeName,
    BigDecimal price,
    int quota) {
}
