package io.moji.conference.catalogue.adapter.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PostLoad;
import jakarta.persistence.PostPersist;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Persistable;

@Entity
@Getter
@Setter
@Table(name = "venue")
@NoArgsConstructor
public class VenueEntity implements Persistable<UUID> {

  @Id
  @Column(name = "id", nullable = false)
  private UUID id;

  @Column(nullable = false, length = 100)
  private String name;
  @Column(nullable = false, length = 100)
  private String city;

  @Column(nullable = false)
  private Integer capacity;

  @Transient
  private boolean isNew = true;

  public VenueEntity(UUID id, String name, String city, int capacity) {
    this.id = id;
    update(name, city, capacity);
  }

  public void update(String name, String city, int capacity) {
    this.name = name;
    this.city = city;
    this.capacity = capacity;
  }

  @PostLoad
  @PostPersist
  void markNotNew() {
    this.isNew = false;
  }

  @Override
  public @Nullable UUID getId() {
    return id;
  }

  @Override
  @Transient
  public boolean isNew() {
    return isNew;
  }
}
