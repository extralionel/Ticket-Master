package io.moji.conference.catalogue.domain;

import io.moji.conference.catalogue.domain.exception.CatalogueException;
import io.moji.conference.catalogue.domain.id.EventId;
import io.moji.conference.catalogue.domain.id.OrganizerId;
import io.moji.conference.catalogue.domain.id.VenueId;
import io.moji.conference.catalogue.domain.model.Money;
import io.moji.conference.catalogue.domain.model.Quota;
import io.moji.conference.catalogue.domain.model.Text;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Event {
  private final EventId id;
  private final VenueId venueId;
  private final OrganizerId organizerId;
  private final String name;
  private final String description;
  private final Instant startsAt;
  private EventStatus status;
  private final List<TicketType> ticketTypes;

  private Event(EventId id, VenueId venueId, OrganizerId organizerId, String name, String description,
      Instant startsAt, EventStatus status, List<TicketType> ticketTypes) {
    this.id = Objects.requireNonNull(id, "Event id must not be null");
    this.venueId = Objects.requireNonNull(venueId, "Venue id must not be null");
    this.organizerId = Objects.requireNonNull(organizerId, "Organizer id must not be null");
    this.name = Text.required(name, "Event name", 200);
    this.description = description == null || description.isBlank() ? null : description.strip();
    this.startsAt = Objects.requireNonNull(startsAt, "Event start must not be null");
    this.status = Objects.requireNonNull(status, "Event status must not be null");
    this.ticketTypes = new ArrayList<>(Objects.requireNonNull(ticketTypes));
  }

  /** A new event always starts as a DRAFT with no ticket types. */
  public static Event create(OrganizerId organizerId, VenueId venueId, String name, String description, Instant startsAt) {
    return new Event(EventId.newId(), venueId, organizerId, name, description, startsAt,
        EventStatus.DRAFT, List.of());
  }

  /**
   * Rebuilds an existing event. The constructor still validates every field,
   * so corrupt data from the database cannot produce an invalid Event.
   */
  public static Event reconstitute(EventId id, VenueId venueId, OrganizerId organizerId, String name, String description,
      Instant startsAt, EventStatus status, List<TicketType> ticketTypes) {
    return new Event(id, venueId, organizerId, name, description, startsAt, status, ticketTypes);
  }

  /** Ownership is a fact about the event; whether admins may override it is application policy. */
  public boolean isOrganizedBy(OrganizerId candidate) {
    return organizerId.equals(candidate);
  }

  public TicketType addTicketType(String name, Money price, Quota quota) {
    if (status == EventStatus.CANCELLED) {
      throw new CatalogueException("Cannot add ticket types to a cancelled event");
    }

    boolean nameTaken = ticketTypes.stream()
        .anyMatch(existing -> existing.name()
        .equalsIgnoreCase(name == null ? "" : name.strip()));
    if (nameTaken) {
      throw new CatalogueException("Ticket type already exists: " + name);
    }
    TicketType ticketType = TicketType.create(name, price, quota);
    ticketTypes.add(ticketType);
    return ticketType;
  }

  public void publish() {
    if (status != EventStatus.DRAFT) {
      throw new CatalogueException("Only draft events can be published. Current status: " + status);
    }
    if (ticketTypes.isEmpty()) {
      throw new CatalogueException("An event needs at least one ticket type to be published");
    }
    status = EventStatus.PUBLISHED;
  }

  public void cancel() {
    if (status == EventStatus.CANCELLED) {
      throw new CatalogueException("Event is already cancelled");
    }
    status = EventStatus.CANCELLED;
  }

  /** Tickets can be bought only for published events that have not started yet. */
  public boolean isOnSale(Instant now) {
    return status == EventStatus.PUBLISHED && startsAt.isAfter(now);
  }

  public EventId id() {
    return id;
  }

  public VenueId venueId() {
    return venueId;
  }

  public String name() {
    return name;
  }

  public String description() {
    return description;
  }

  public Instant startsAt() {
    return startsAt;
  }

  public EventStatus status() {
    return status;
  }

  public OrganizerId organizerId() {
    return organizerId;
  }

  public List<TicketType> ticketTypes() {
    return Collections.unmodifiableList(ticketTypes);
  }
}
