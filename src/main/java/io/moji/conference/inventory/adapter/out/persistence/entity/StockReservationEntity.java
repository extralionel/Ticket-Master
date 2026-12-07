package io.moji.conference.inventory.adapter.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.PostLoad;
import jakarta.persistence.PostPersist;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import java.time.Instant;
import org.springframework.data.domain.Persistable;

@Entity
@Table(name = "stock_reservation")
public class StockReservationEntity implements Persistable<StockReservationId> {

  @EmbeddedId
  private StockReservationId id;

  @Column(nullable = false)
  private int quantity;

  @Column(name = "expires_at", nullable = false)
  private Instant expiresAt;

  @Transient
  private boolean isNew = true;

  protected StockReservationEntity() {
    // Required by JPA
  }

  public StockReservationEntity(StockReservationId id, int quantity, Instant expiresAt) {
    this.id = id;
    this.quantity = quantity;
    this.expiresAt = expiresAt;
  }

  @PostLoad
  @PostPersist
  void markNotNew() {
    this.isNew = false;
  }

  @Override
  public StockReservationId getId() {
    return id;
  }

  @Override
  public boolean isNew() {
    return isNew;
  }

  public int getQuantity() {
    return quantity;
  }

  public Instant getExpiresAt() {
    return expiresAt;
  }
}