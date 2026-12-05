package io.moji.conference.orders.adapter.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.math.BigDecimal;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Embeddable
@NoArgsConstructor
public class OrderLineEmbeddable {

  @Column(name = "ticket_type_id", nullable = false)
  private UUID ticketTypeId;

  @Column(name = "ticket_type_name", nullable = false, length = 50)
  private String ticketTypeName;

  @Column(name = "unit_price", nullable = false, precision = 10, scale = 2)
  private BigDecimal unitPrice;

  @Column(nullable = false)
  private int quantity;

  public OrderLineEmbeddable(UUID ticketTypeId, String ticketTypeName, BigDecimal unitPrice,
      int quantity) {
    this.ticketTypeId = ticketTypeId;
    this.ticketTypeName = ticketTypeName;
    this.unitPrice = unitPrice;
    this.quantity = quantity;
  }

}
