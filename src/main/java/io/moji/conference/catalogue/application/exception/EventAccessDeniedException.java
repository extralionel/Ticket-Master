package io.moji.conference.catalogue.application.exception;

import io.moji.conference.catalogue.domain.id.EventId;

/** Our own exception, not Spring's AccessDeniedException: the application layer stays framework-free. */
public class EventAccessDeniedException extends RuntimeException {

  public EventAccessDeniedException(EventId id) {
    super("Only the event's organizer can manage event " + id.value());
  }
}