package io.moji.conference.catalogue.adapter.in.web.dto.response;

import io.moji.conference.catalogue.domain.Venue;
import java.util.UUID;

public record VenueResponse(UUID id, String name, String city, int capacity) {
  public static VenueResponse from(Venue venue) {
    return new VenueResponse(venue.id().value(), venue.name(), venue.city(), venue.capacity());
  }
}
