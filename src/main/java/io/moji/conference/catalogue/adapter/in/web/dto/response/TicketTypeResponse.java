package io.moji.conference.catalogue.adapter.in.web.dto.response;

import io.moji.conference.catalogue.domain.TicketType;
import java.math.BigDecimal;
import java.util.UUID;

public record TicketTypeResponse(UUID id, String name, BigDecimal price, int quota) {

  public static TicketTypeResponse from(TicketType ticketType) {
    return new TicketTypeResponse(
        ticketType.id().value(),
        ticketType.name(),
        ticketType.price().amount(),
        ticketType.quota().value());
  }
}
