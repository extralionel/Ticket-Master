package io.moji.conference.catalogue.adapter.out.persistence;

import io.moji.conference.catalogue.domain.EventStatus;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PostLoad;
import jakarta.persistence.PostPersist;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Persistable;

@Entity
@Getter
@Setter
@Table(name = "event")
public class EventEntity implements Persistable<UUID> {

  @Id
  private UUID id;

  // Another aggregate: referenced by id only, no @ManyToOne to VenueJpaEntity
  @Column(name = "venue_id", nullable = false)
  private UUID venueId;

  @Column(nullable = false, length = 200)
  private String name;

  @Column(columnDefinition = "text")
  private String description;

  @Column(name = "starts_at", nullable = false)
  private Instant startsAt;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 20)
  private EventStatus status;

  @Transient
  private boolean isNew = true;

  @OneToMany(mappedBy = "event", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<TicketTypeEntity> ticketTypes = new ArrayList<>();

  public EventEntity() {
  }

  public EventEntity(UUID id) {
    this.id = id;
  }

  @PostLoad
  @PostPersist
  void markNotNew() {
    this.isNew = false;
  }

  public void update(UUID venueId, String name, String description, Instant startsAt,
      EventStatus status) {
    this.venueId = venueId;
    this.name = name;
    this.description = description;
    this.startsAt = startsAt;
    this.status = status;
  }

  // Helpers keep both sides of the bidirectional relationship in sync
  public void addTicketType(TicketTypeEntity ticketType) {
    ticketTypes.add(ticketType);
    ticketType.setEvent(this);
  }

  public void removeTicketType(TicketTypeEntity ticketType) {
    ticketTypes.remove(ticketType);
    ticketType.setEvent(null);
  }

  @Override
  public @Nullable UUID getId() {
    return null;
  }

  @Override
  public boolean isNew() {
    return isNew;
  }
}
