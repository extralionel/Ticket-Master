package io.moji.conference.inventory.adapter.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PostLoad;
import jakarta.persistence.PostPersist;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import jakarta.persistence.Version;
import java.util.UUID;
import org.springframework.data.domain.Persistable;

@Entity
@Table(name = "ticket_stock")
public class TicketStockEntity implements Persistable<UUID> {
  @Id
  @Column(name = "ticket_type_id")
  private UUID ticketTypeId;

  @Column(name = "event_id", nullable = false)
  private UUID eventId;

  @Column(nullable = false)
  private int quota;

  @Column(nullable = false)
  private int reserved;

  @Column(nullable = false)
  private int sold;

  // Hibernate adds "AND version = ?" to every UPDATE and increments it
  @Version
  @Column(nullable = false)
  private long version;

  @Transient
  private boolean isNew = true;

  protected TicketStockEntity() {
    // Required by JPA
  }

  public TicketStockEntity(UUID ticketTypeId, UUID eventId, int quota) {
    this.ticketTypeId = ticketTypeId;
    this.eventId = eventId;
    this.quota = quota;
  }

  public void updateCounters(int reserved, int sold) {
    this.reserved = reserved;
    this.sold = sold;
  }

  @PostLoad
  @PostPersist
  void markNotNew() {
    this.isNew = false;
  }

  @Override
  public UUID getId() {
    return ticketTypeId;
  }

  @Override
  public boolean isNew() {
    return isNew;
  }

  public UUID getEventId() {
    return eventId;
  }

  public int getQuota() {
    return quota;
  }

  public int getReserved() {
    return reserved;
  }

  public int getSold() {
    return sold;
  }
}
