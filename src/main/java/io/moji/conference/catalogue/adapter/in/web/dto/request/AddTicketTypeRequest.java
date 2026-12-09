package io.moji.conference.catalogue.adapter.in.web.dto.request;

import io.moji.conference.catalogue.application.port.in.command.Actor;
import io.moji.conference.catalogue.application.port.in.command.AddTicketTypeCommand;
import io.moji.conference.catalogue.domain.id.EventId;
import io.moji.conference.catalogue.domain.model.Money;
import io.moji.conference.catalogue.domain.model.Quota;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.UUID;

public record AddTicketTypeRequest(
    @NotBlank @Size(max = 50) String name,
    @NotNull @PositiveOrZero @Digits(integer = 8, fraction = 2) BigDecimal price,
    @NotNull @Positive Integer quota) {

  public AddTicketTypeCommand toCommand(UUID eventId, Actor actor) {
    return new AddTicketTypeCommand(new EventId(eventId), name, new Money(price), new Quota(quota), actor);
  }
}
