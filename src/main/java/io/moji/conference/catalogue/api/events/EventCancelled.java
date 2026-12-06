package io.moji.conference.catalogue.api.events;

import java.time.Instant;
import java.util.UUID;

/**
 * Published when an event is cancelled. Other modules react to it; the catalogue doesn't know
 * who listens. Plain types only: it is serialized into the event_publication table.
 */
public record EventCancelled(UUID eventId, Instant cancelledAt) {
}