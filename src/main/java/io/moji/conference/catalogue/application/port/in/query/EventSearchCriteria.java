package io.moji.conference.catalogue.application.port.in.query;

import io.moji.conference.catalogue.domain.EventStatus;
import java.time.Instant;
import java.util.Objects;

/**
 * Search filters. Null filters are ignored. Input validation happens at the edge
 * (web adapter); here we only guarantee the criteria are usable.
 */
public record EventSearchCriteria(
    String city,
    EventStatus status,
    Instant from,
    Instant to,
    String text,
    int page,
    int size,
    EventSortField sortBy,
    boolean ascending) {

  public EventSearchCriteria {
    Objects.requireNonNull(status, "status must not be null");
    Objects.requireNonNull(sortBy, "sortBy must not be null");
    if (page < 0 || size < 1) {
      throw new IllegalArgumentException("Invalid page " + page + " or size " + size);
    }
  }
}