package io.moji.conference.catalogue.adapter.in.web.dto.request;

import io.moji.conference.catalogue.application.port.in.command.CreateVenueCommand;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CreateVenueRequest(
    @NotBlank @Size(max = 150) String name,
    @NotBlank @Size(max = 100) String city,
    @NotNull @Positive int capacity
) {

  public CreateVenueCommand toCommand() {
    return new CreateVenueCommand(name, city, capacity);
  }

}
