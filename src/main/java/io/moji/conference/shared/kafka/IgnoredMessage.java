package io.moji.conference.shared.kafka;

/** A message of a type this consumer doesn't handle. Dropped by the container's filter. */
record IgnoredMessage(String type) {
}