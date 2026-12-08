package io.moji.conference.inventory.adapter.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

/** Composite key (order_id, ticket_type_id). JPA requires Serializable, equals and hashCode. */
@Embeddable
public class StockReservationId implements Serializable {

  @Column(name = "order_id", nullable = false)
  private UUID orderId;

  @Column(name = "ticket_type_id", nullable = false)
  private UUID ticketTypeId;

  protected StockReservationId() {
    // Required by JPA
  }

  public StockReservationId(UUID orderId, UUID ticketTypeId) {
    this.orderId = orderId;
    this.ticketTypeId = ticketTypeId;
  }

  public UUID getOrderId() {
    return orderId;
  }

  public UUID getTicketTypeId() {
    return ticketTypeId;
  }

  @Override
  public boolean equals(Object other) {
    return other instanceof StockReservationId that
        && Objects.equals(orderId, that.orderId)
        && Objects.equals(ticketTypeId, that.ticketTypeId);
  }

  @Override
  public int hashCode() {
    return Objects.hash(orderId, ticketTypeId);
  }
}