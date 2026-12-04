package io.moji.conference.catalogue.domain;

import io.moji.conference.catalogue.domain.exception.CatalogueException;
import io.moji.conference.catalogue.domain.id.VenueId;
import io.moji.conference.catalogue.domain.model.Text;
import java.util.Objects;

public class Venue {

  private VenueId id;
  private String name;
  private String city;
  private Integer capacity;

  private Venue(VenueId id, String name, String city, int capacity) {
    this.id = Objects.requireNonNull(id, "Venue id must not be null");
    this.name = Text.required(name, "Venue name", 150);
    this.city = Text.required(city, "Venue city", 100);
    if (capacity <= 0) {
      throw new CatalogueException("Venue capacity must be greater than 0: " + capacity);
    }
    this.capacity = capacity;
  }

  /** A brand-new venue: the domain assigns its identity. */
  public static Venue create(String name, String city, int capacity) {
    return new Venue(VenueId.newId(), name, city, capacity);
  }

  /** Rebuilds a venue that already exists (for example, loaded from the database). */
  public static Venue reconstitute(VenueId id, String name, String city, int capacity) {
    return new Venue(id, name, city, capacity);
  }

  public VenueId id() {
    return id;
  }

  public String name() {
    return name;
  }

  public String city() {
    return city;
  }

  public int capacity() {
    return capacity;
  }
}
