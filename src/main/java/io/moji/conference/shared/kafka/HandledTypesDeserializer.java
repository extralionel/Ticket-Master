package io.moji.conference.shared.kafka;

import static java.nio.charset.StandardCharsets.UTF_8;

import java.util.Set;
import org.apache.kafka.common.header.Header;
import org.apache.kafka.common.header.Headers;
import org.apache.kafka.common.serialization.Deserializer;

/**
 * Looks at the type header BEFORE parsing. A type this consumer doesn't handle is never
 * deserialized: it becomes an IgnoredMessage, which the container's filter drops.
 * A type it DOES handle goes to the real deserializer, so a broken one still reaches the DLT.
 */
final class HandledTypesDeserializer implements Deserializer<Object> {

  private final Set<String> handledTypes;
  private final Deserializer<Object> delegate;

  HandledTypesDeserializer(Set<String> handledTypes, Deserializer<Object> delegate) {
    this.handledTypes = Set.copyOf(handledTypes);
    this.delegate = delegate;
  }

  @Override
  public Object deserialize(String topic, byte[] data) {
    return delegate.deserialize(topic, data);
  }

  @Override
  public Object deserialize(String topic, Headers headers, byte[] data) {
    Header type = headers.lastHeader(ReliableConsumers.TYPE_HEADER);
    if (type != null) {
      String name = new String(type.value(), UTF_8);
      if (!handledTypes.contains(name)) {
        return new IgnoredMessage(name);
      }
    }
    return delegate.deserialize(topic, headers, data);
  }

  @Override
  public void close() {
    delegate.close();
  }
}