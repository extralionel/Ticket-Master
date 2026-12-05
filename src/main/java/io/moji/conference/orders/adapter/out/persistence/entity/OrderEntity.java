package io.moji.conference.orders.adapter.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity
@Table(name = "orders") // prevent postgres DB reserved name
public class OrderEntity {

  @Id
  @Column(name = "id", nullable = false)
  private UUID id;

}
