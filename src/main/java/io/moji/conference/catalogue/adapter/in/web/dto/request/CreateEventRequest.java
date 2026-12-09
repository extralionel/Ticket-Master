package io.moji.conference.catalogue.adapter.in.web.dto.request;

import io.moji.conference.catalogue.application.port.in.command.CreateEventCommand;
import io.moji.conference.catalogue.domain.id.OrganizerId;
import io.moji.conference.catalogue.domain.id.VenueId;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.UUID;

public record CreateEventRequest(
    @NotNull UUID venueId,
    @NotBlank @Size(max = 200) String name,
    @Size(max = 2000) String description,
    @NotNull @Future Instant startsAt) {

  // CreateEventRequest
  public CreateEventCommand toCommand(OrganizerId organizerId) {
    return new CreateEventCommand(organizerId, new VenueId(venueId), name, description, startsAt);
  }
}
