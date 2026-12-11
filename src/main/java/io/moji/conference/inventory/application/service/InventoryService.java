package io.moji.conference.inventory.application.service;

import io.moji.conference.inventory.api.InsufficientStockException;
import io.moji.conference.inventory.api.InventoryApi;
import io.moji.conference.inventory.application.port.in.RegisterStockUseCase;
import io.moji.conference.inventory.application.port.out.StockReservationRepository;
import io.moji.conference.inventory.application.port.out.TicketStockRepository;
import io.moji.conference.inventory.domain.StockReservation;
import io.moji.conference.inventory.domain.TicketStock;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class InventoryService implements InventoryApi, RegisterStockUseCase {

  private final TicketStockRepository stocks;
  private final StockReservationRepository reservations;
  private final LockingStrategy strategy;

  public InventoryService(TicketStockRepository stocks, StockReservationRepository reservations,
      @Value("${ticketflow.inventory.locking:OPTIMISTIC}") LockingStrategy strategy) {
    this.stocks = stocks;
    this.reservations = reservations;
    this.strategy = strategy;
  }

  @Override
  public void reserve(UUID orderId, Map<UUID, Integer> quantities, Instant expiresAt) {
    List<UUID> sortedIds = quantities.keySet().stream().sorted().toList();

    switch (strategy) {
      case OPTIMISTIC -> reserveInMemory(quantities, stocks.findAllById(sortedIds));
      case PESSIMISTIC -> reserveInMemory(quantities, stocks.findAllByIdForUpdate(sortedIds));
      case ATOMIC -> reserveAtomically(quantities, sortedIds);
    }

    reservations.saveAll(quantities.entrySet().stream()
        .map(line -> new StockReservation(orderId, line.getKey(), line.getValue(), expiresAt))
        .toList());
  }

  @Override
  public void release(UUID orderId) {
    List<StockReservation> held = reservations.lockByOrderId(orderId);
    for (StockReservation reservation : held) {
      if (!stocks.tryRelease(reservation.ticketTypeId(), reservation.quantity())) {
        // reserved < quantity: the counters are already wrong. Fail loudly, never hide it
        throw new IllegalStateException("Stock for " + reservation.ticketTypeId()
            + " has fewer reserved tickets than order " + orderId + " holds");

      }
    }
    reservations.deleteByOrderId(orderId);
  }

  @Override
  public void confirm(UUID orderId) {
    List<StockReservation> held = reservations.lockByOrderId(orderId);
    for (StockReservation reservation : held) {
      if (!stocks.tryMarkSold(reservation.ticketTypeId(), reservation.quantity())) {
        throw new IllegalStateException("Stock for " + reservation.ticketTypeId()
            + " has fewer reserved tickets than order " + orderId + " holds");
      }
    }
    reservations.deleteByOrderId(orderId);
  }

  /**
   * ATOMIC: the database checks and writes in one statement, serialized per row.
   * No reads, no retries. The "enough tickets" rule now lives in SQL, not in TicketStock.
   */
  private void reserveAtomically(Map<UUID, Integer> quantities, List<UUID> sortedIds) {
    for (UUID ticketTypeId : sortedIds) {
      Integer quantity = quantities.get(ticketTypeId);
      if (!stocks.tryReserve(ticketTypeId, quantity)) {
        int available = stocks.findAllById(List.of(ticketTypeId)).stream()
            .mapToInt(TicketStock::available)
            .findFirst().orElse(0);
        throw new InsufficientStockException(ticketTypeId, quantity, available);
      }
    }

  }

  /**
   * Read, decide in the domain (TicketStock.reserve), write back. The rule stays in the model.
   * OPTIMISTIC: nobody waits; a concurrent change makes our UPDATE fail at flush time
   * (OptimisticLockingFailureException) and OrderService retries the whole transaction.
   * PESSIMISTIC: the rows were loaded with FOR UPDATE, so concurrent requests wait their turn.
   */
  private void reserveInMemory(Map<UUID, Integer> quantities, List<TicketStock> loaded) {
    Map<UUID, TicketStock> stockById = loaded.stream()
        .collect(Collectors.toMap(TicketStock::ticketTypeId, Function.identity()));
    quantities.forEach((ticketTypeId, quantity) -> {
      TicketStock stock = stockById.get(ticketTypeId);
      int available = stock == null ? 0 : stock.available();
      if (available < quantity) {
        throw new InsufficientStockException(ticketTypeId, quantity, available);
      }
    });

    quantities.forEach((ticketTypeId, quantity) -> {
      TicketStock stock = stockById.get(ticketTypeId);
      stock.reserve(quantity);
      stocks.save(stock);
    });
  }

  @Override
  public void registerStock(UUID eventId, UUID ticketTypeId, int quota) {
    if (stocks.existsById(ticketTypeId)) {
      return; // already saved
    }

    stocks.save(TicketStock.create(ticketTypeId, eventId, quota));
  }
}
