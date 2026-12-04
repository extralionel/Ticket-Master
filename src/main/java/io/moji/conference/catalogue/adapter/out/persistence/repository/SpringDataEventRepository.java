package io.moji.conference.catalogue.adapter.out.persistence.repository;

import io.moji.conference.catalogue.adapter.out.persistence.entity.EventEntity;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SpringDataEventRepository extends JpaRepository<EventEntity, UUID> {

}
