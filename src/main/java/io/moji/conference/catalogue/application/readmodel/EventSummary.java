package io.moji.conference.catalogue.application.readmodel;

import io.moji.conference.catalogue.domain.EventStatus;
import java.time.Instant;
import java.util.UUID;

/** Read model for listings: exactly the columns the screen needs, no aggregate. */
public record EventSummary(
    UUID id,
    String name,
    Instant startsAt,
    EventStatus status,
    String venueName,
    String city) {
}