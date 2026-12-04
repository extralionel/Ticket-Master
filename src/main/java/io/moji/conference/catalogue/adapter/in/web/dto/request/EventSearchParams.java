package io.moji.conference.catalogue.adapter.in.web.dto.request;

import io.moji.conference.catalogue.application.port.in.query.EventSearchCriteria;
import io.moji.conference.catalogue.application.port.in.query.EventSortField;
import io.moji.conference.catalogue.domain.EventStatus;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.Objects;

public record EventSearchParams(
    @Size(max = 100) String city,
    EventStatus status,
    Instant from,
    Instant to,
    @Size(max = 100) String q,
    @Min(0) Integer page,
    @Min(1) @Max(100) Integer size,
    @Pattern(
        regexp = "^(startsAt|name)(,(asc|desc))?$",
        message = "must be startsAt or name, optionally followed by ,asc or ,desc")
    String sort
) {

  @AssertTrue(message = "'from' must not be after 'to'")
  public boolean isDateRangeValid() {
    return from == null || to == null || !from.isAfter(to);
  }

  public EventSearchCriteria toCriteria() {
    String[] sortParts = Objects.requireNonNullElse(sort, "startsAt,asc").split(",");
    EventSortField sortBy = "name".equals(sortParts[0]) ? EventSortField.NAME : EventSortField.STARTS_AT;
    boolean ascending = sortParts.length < 2 || "asc".equals(sortParts[1]);

    return new EventSearchCriteria(
        city,
        Objects.requireNonNullElse(status, EventStatus.PUBLISHED),  // public catalogue: no drafts
        from,
        to,
        q,
        Objects.requireNonNullElse(page, 0),
        Objects.requireNonNullElse(size, 20),
        sortBy,
        ascending);
  }

}
