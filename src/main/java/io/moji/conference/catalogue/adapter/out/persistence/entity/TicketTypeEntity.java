package io.moji.conference.catalogue.adapter.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@Table(name = "ticket_type")
public class TicketTypeEntity {

  @Id
  private UUID id;

  // @ManyToOne is EAGER by default: always set LAZY explicitly
  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "event_id", nullable = false)
  private EventEntity event;

  @Column(nullable = false, length = 50)
  private String name;

  @Column(nullable = false, precision = 10, scale = 2)
  private BigDecimal price;

  @Column(nullable = false)
  private int quota;

  protected TicketTypeEntity() {
    // Required by JPA
  }

  public TicketTypeEntity(UUID id, String name, BigDecimal price, int quota) {
    this.id = id;
    update(name, price, quota);
  }

  public void update(String name, BigDecimal price, int quota) {
    this.name = name;
    this.price = price;
    this.quota = quota;
  }
}
