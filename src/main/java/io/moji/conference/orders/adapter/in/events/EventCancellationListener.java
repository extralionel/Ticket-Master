package io.moji.conference.orders.adapter.in.events;

import io.moji.conference.catalogue.api.events.EventCancelled;
import io.moji.conference.orders.application.port.in.usecase.CancelOrdersForEventUseCase;
import lombok.extern.slf4j.Slf4j;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class EventCancellationListener {
  private final CancelOrdersForEventUseCase  cancelOrdersForEventUseCase;

  public EventCancellationListener(CancelOrdersForEventUseCase cancelOrdersForEventUseCase) {
    this.cancelOrdersForEventUseCase = cancelOrdersForEventUseCase;
  }

  @ApplicationModuleListener
  void on(EventCancelled event) {
    int total = cancelOrdersForEventUseCase.cancelOrdersForEvent(event.eventId(), "Event cancelled");
    log.info("Event {} cancelled: {} orders cancelled.", event.eventId(), total);
  }
}