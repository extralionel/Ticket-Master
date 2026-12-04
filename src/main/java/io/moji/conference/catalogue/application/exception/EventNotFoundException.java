package io.moji.conference.catalogue.application.exception;

import io.moji.conference.catalogue.domain.id.EventId;

public class EventNotFoundException extends RuntimeException {

  public EventNotFoundException(EventId id) {
    super("Event not found: " + id.value());
  }
}
