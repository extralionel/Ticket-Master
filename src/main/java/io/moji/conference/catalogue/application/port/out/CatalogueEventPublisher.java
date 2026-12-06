package io.moji.conference.catalogue.application.port.out;

import io.moji.conference.catalogue.api.events.EventCancelled;

public interface CatalogueEventPublisher {

  void publish(EventCancelled event);

}
