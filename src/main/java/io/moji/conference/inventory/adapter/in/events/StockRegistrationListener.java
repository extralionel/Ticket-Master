package io.moji.conference.inventory.adapter.in.events;

import io.moji.conference.catalogue.api.events.TicketTypeAdded;
import io.moji.conference.inventory.application.port.in.RegisterStockUseCase;
import lombok.extern.slf4j.Slf4j;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class StockRegistrationListener {
  private final RegisterStockUseCase registerStock;

  public StockRegistrationListener(RegisterStockUseCase registerStock) {
    this.registerStock = registerStock;
  }

  @ApplicationModuleListener
  public void on(TicketTypeAdded event) {
    registerStock.registerStock(event.eventId(), event.ticketTypeId(), event.quota());
    log.info("Stock registered for ticket type {} (quota {})", event.ticketTypeId(), event.quota());
  }
}
