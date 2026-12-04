package io.moji.conference.catalogue.adapter.out.persistence.repository;

import io.moji.conference.catalogue.adapter.out.persistence.EventEntity;
import io.moji.conference.catalogue.adapter.out.persistence.TicketTypeEntity;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SpringDataTicketTypeRepository extends JpaRepository<TicketTypeEntity, UUID> {

}
