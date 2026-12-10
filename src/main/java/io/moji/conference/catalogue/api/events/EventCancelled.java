package io.moji.conference.catalogue.api.events;

import java.time.Instant;
import java.util.UUID;
import org.springframework.modulith.events.Externalized;

/**
 * Published when an event is cancelled. In-process listeners still receive it; @Externalized
 * also sends it to Kafka, AFTER the commit, through the Event Publication Registry.
 * Key = eventId: every message about the same event lands on the same partition, in order.
 */
@Externalized("ticketflow.catalogue.v1::#{#this.eventId().toString()}")
public record EventCancelled(UUID eventId, Instant cancelledAt) {
}