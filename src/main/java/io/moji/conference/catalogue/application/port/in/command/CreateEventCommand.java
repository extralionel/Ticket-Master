package io.moji.conference.catalogue.application.port.in.command;

import io.moji.conference.catalogue.domain.id.OrganizerId;
import io.moji.conference.catalogue.domain.id.VenueId;
import java.time.Instant;

public record CreateEventCommand(OrganizerId organizerId, VenueId venueId, String name,
                                 String description, Instant startsAt) {

}
