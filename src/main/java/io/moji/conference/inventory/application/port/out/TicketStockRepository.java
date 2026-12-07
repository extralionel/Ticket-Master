package io.moji.conference.inventory.application.port.out;

import io.moji.conference.inventory.domain.TicketStock;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface TicketStockRepository {
  List<TicketStock> findAllById(Collection<UUID> ticketTypeIds);
  boolean existsById(UUID ticketTypeId);
  void save(TicketStock stock);
}