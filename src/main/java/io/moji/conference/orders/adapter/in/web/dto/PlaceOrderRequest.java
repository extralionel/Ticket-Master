package io.moji.conference.orders.adapter.in.web.dto;

import io.moji.conference.orders.application.port.in.command.PlaceOrderCommand;
import io.moji.conference.orders.domain.id.BuyerId;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.UUID;

public record PlaceOrderRequest(
    @NotNull UUID eventId,
    @NotEmpty @Size(max = 6) List<@Valid @NotNull LineRequest> lines) {

  public record LineRequest(
      @NotNull UUID ticketTypeId,
      @NotNull @Min(1) @Max(6) Integer quantity) {
  }

  public PlaceOrderCommand toCommand(BuyerId buyerId, String buyerEmail) {
    return new PlaceOrderCommand(buyerId, buyerEmail, eventId, lines.stream()
        .map(line -> new PlaceOrderCommand.Line(line.ticketTypeId(), line.quantity()))
        .toList());
  }
}