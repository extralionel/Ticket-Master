package io.moji.conference.inventory.application.port.out;

import io.moji.conference.inventory.domain.TicketStock;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface TicketStockRepository {

  List<TicketStock> findAllById(Collection<UUID> ticketTypeIds);

  /** Loads and locks the rows until the transaction ends (SELECT ... FOR UPDATE). */
  List<TicketStock> findAllByIdForUpdate(Collection<UUID> ticketTypeIds);

  /** Reserves atomically if enough tickets are left. Returns false if not. */
  boolean tryReserve(UUID ticketTypeId, int quantity);

  boolean existsById(UUID ticketTypeId);

  void save(TicketStock stock);

  /** Atomically returns tickets to stock. False if the counter is lower than the quantity. */
  boolean tryRelease(UUID ticketTypeId, int quantity);

  /** Atomically moves tickets from reserved to sold. False if reserved is lower than quantity. */
  boolean tryMarkSold(UUID ticketTypeId, int quantity);
}