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
import org.springframework.stereotype.Service;

@Service
public class InventoryService implements InventoryApi, RegisterStockUseCase {

  private final TicketStockRepository stocks;
  private final StockReservationRepository reservations;

  public InventoryService(TicketStockRepository stocks, StockReservationRepository reservations) {
    this.stocks = stocks;
    this.reservations = reservations;
  }

  @Override
  public void reserve(UUID orderId, Map<UUID, Integer> quantities, Instant expiresAt) {
    Map<UUID, TicketStock> stockById = stocks.findAllById(quantities.keySet()).stream()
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

    List<StockReservation> held = quantities.entrySet().stream()
        .map(line -> new StockReservation(orderId, line.getKey(), line.getValue(), expiresAt))
        .toList();
    reservations.saveAll(held);
  }

  @Override
  public void registerStock(UUID eventId, UUID ticketTypeId, int quota) {
    if (stocks.existsById(ticketTypeId)) {
      return; // already saved
    }

    stocks.save(TicketStock.create(ticketTypeId, eventId, quota));
  }
}
