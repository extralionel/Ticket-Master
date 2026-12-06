package io.moji.conference.catalogue.api.events;

import java.time.Instant;
import java.util.UUID;

public record EventCancelled(UUID eventId, Instant cancelledAt) {

}
