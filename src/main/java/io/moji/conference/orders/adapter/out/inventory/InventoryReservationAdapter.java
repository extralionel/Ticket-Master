package io.moji.conference.orders.adapter.out.inventory;

import io.moji.conference.inventory.api.InsufficientStockException;
import io.moji.conference.inventory.api.InventoryApi;
import io.moji.conference.orders.application.exception.NotEnoughTicketsException;
import io.moji.conference.orders.application.port.out.TicketReservations;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class InventoryReservationAdapter implements TicketReservations {

  private final InventoryApi inventory;

  public InventoryReservationAdapter(InventoryApi inventory) {
    this.inventory = inventory;
  }

  @Override
  public void reserve(UUID orderId, Map<UUID, Integer> quantities, Instant until) {
    try {
      inventory.reserve(orderId, quantities, until);
    } catch (InsufficientStockException e) {
      throw new NotEnoughTicketsException(e.ticketTypeId(), e.requested(), e.available());
    }  }

  @Override
  public void release(UUID orderId) {
    inventory.release(orderId);
  }

  @Override
  public void confirm(UUID orderId) {
    inventory.confirm(orderId);
  }
}
