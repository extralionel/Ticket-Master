package io.moji.conference.orders.application.port.in.command;

import java.util.List;
import java.util.UUID;

public record PlaceOrderCommand(String buyerEmail, UUID eventId, List<Line> lines) {

  public PlaceOrderCommand {
    lines = List.copyOf(lines);
  }

  public record Line(UUID ticketTypeId, int quantity) {
  }
}
