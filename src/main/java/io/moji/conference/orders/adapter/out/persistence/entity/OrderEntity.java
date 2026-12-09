package io.moji.conference.orders.adapter.out.persistence.entity;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.PostLoad;
import jakarta.persistence.PostPersist;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import jakarta.persistence.Version;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import lombok.Getter;
import org.springframework.data.domain.Persistable;

@Entity
@Getter
@Table(name = "orders") // prevent postgres DB reserved name
public class OrderEntity implements Persistable<UUID> {

  @Id
  private UUID id;

  @Column(name = "buyer_email", nullable = false, length = 254)
  private String buyerEmail;

  @Column(name = "buyer_id", nullable = false)
  private UUID buyerId;

  @Column(name = "event_id", nullable = false)
  private UUID eventId;

  @Column(name = "created_at", nullable = false)
  private Instant createdAt;

  @Column(nullable = false, length = 20)
  private String status;

  @Column(name = "reserved_until")
  private Instant reservedUntil;

  @Column(name = "payment_reference", length = 100)
  private String paymentReference;

  @Column(name = "cancellation_reason", length = 500)
  private String cancellationReason;

  @Column(name = "status_changed_at")
  private Instant statusChangedAt;

  // Value objects: @ElementCollection instead of a child @Entity. The lines live and die with
  // the order. Note that Hibernate rewrites the whole collection when it changes
  @ElementCollection
  @CollectionTable(name = "order_line", joinColumns = @JoinColumn(name = "order_id"))
  private List<OrderLineEmbeddable> lines = new ArrayList<>();

  @Version
  @Column(nullable = false)
  private long version;

  @Transient
  private boolean isNew = true;

  protected OrderEntity() {
    // Required by JPA
  }

  public OrderEntity(UUID id, UUID buyerId, String buyerEmail, UUID eventId, Instant createdAt,
      List<OrderLineEmbeddable> lines) {
    this.id = id;
    this.buyerId = buyerId;
    this.buyerEmail = buyerEmail;
    this.eventId = eventId;
    this.createdAt = createdAt;
    this.lines.addAll(lines);
  }

  /** Writes the state columns together, so they always describe a single state. */
  public void updateState(String status, Instant reservedUntil, String paymentReference,
      String cancellationReason, Instant statusChangedAt) {
    this.status = status;
    this.reservedUntil = reservedUntil;
    this.paymentReference = paymentReference;
    this.cancellationReason = cancellationReason;
    this.statusChangedAt = statusChangedAt;
  }

  @PostLoad
  @PostPersist
  void markNotNew() {
    this.isNew = false;
  }

  @Override
  public boolean isNew() {
    return isNew;
  }
}
