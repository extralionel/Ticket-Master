package io.moji.conference.catalogue.adapter.out.events;

import io.moji.conference.catalogue.api.events.EventCancelled;
import io.moji.conference.catalogue.api.events.TicketTypeAdded;
import io.moji.conference.catalogue.application.port.out.CatalogueEventPublisher;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
public class SpringCatalogueEventPublisher implements CatalogueEventPublisher {

  private final ApplicationEventPublisher events;

  public SpringCatalogueEventPublisher(ApplicationEventPublisher events) {
    this.events = events;
  }

  @Override
  public void publish(EventCancelled event) {
    events.publishEvent(event);
  }

  @Override
  public void publish(TicketTypeAdded event) {
    events.publishEvent(event);
  }
}
