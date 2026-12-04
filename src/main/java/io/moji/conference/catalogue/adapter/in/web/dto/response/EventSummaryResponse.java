package io.moji.conference.catalogue.adapter.in.web.dto.response;

import io.moji.conference.catalogue.application.readmodel.EventSummary;
import java.time.Instant;
import java.util.UUID;

public record EventSummaryResponse(
    UUID id, String name, Instant startsAt, String status, String venueName, String city) {

  public static EventSummaryResponse from(EventSummary summary) {
    return new EventSummaryResponse(summary.id(), summary.name(), summary.startsAt(),
        summary.status().name(), summary.venueName(), summary.city());
  }
}
