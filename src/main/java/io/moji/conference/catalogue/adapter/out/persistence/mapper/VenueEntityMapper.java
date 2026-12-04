package io.moji.conference.catalogue.adapter.out.persistence.mapper;

import io.moji.conference.catalogue.adapter.out.persistence.VenueEntity;
import io.moji.conference.catalogue.domain.Venue;
import io.moji.conference.catalogue.domain.id.VenueId;
import lombok.NoArgsConstructor;

@NoArgsConstructor
public class VenueEntityMapper {

  static Venue toDomain(VenueEntity entity) {
    return Venue.reconstitute(
        new VenueId(entity.getId()),
        entity.getName(),
        entity.getCity(),
        entity.getCapacity());
  }

  static void copyToEntity(Venue venue, VenueEntity entity) {
    entity.update(venue.name(), venue.city(), venue.capacity());
  }
}
