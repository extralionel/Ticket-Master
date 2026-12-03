package io.moji.conference.catalogue.domain;

public class Venue {

  private VenueId id;
  private String name;
  private String city;
  private Integer capacity;

  // TODO: Add validations (?)
  public Venue(String name, String city, Integer capacity) {
    this.name = name;
    this.city = city;
    this.capacity = capacity;
  }

  public static Venue create(String name, String city, Integer capacity) {
    return new Venue(name, city, capacity);
  }
}
