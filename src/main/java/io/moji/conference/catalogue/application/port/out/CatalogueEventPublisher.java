package io.moji.conference.catalogue.application.port.out;

import io.moji.conference.catalogue.api.events.EventCancelled;
import io.moji.conference.catalogue.api.events.TicketTypeAdded;

public interface CatalogueEventPublisher {

  void publish(EventCancelled event);
  void publish(TicketTypeAdded event);

}
