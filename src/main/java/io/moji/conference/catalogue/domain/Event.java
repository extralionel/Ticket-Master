package io.moji.conference.catalogue.domain;

public class Event {
  private EventId id;
  private VenueId venueId;
  private String name;
  private String description;
  private LocalTimeDate startsAt;
  private EventStatus status;
}
