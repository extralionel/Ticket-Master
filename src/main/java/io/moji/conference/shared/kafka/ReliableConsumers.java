package io.moji.conference.shared.kafka;

import static java.nio.charset.StandardCharsets.UTF_8;
import static java.util.stream.Collectors.joining;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.serialization.ByteArraySerializer;
import org.apache.kafka.common.serialization.Deserializer;
import org.apache.kafka.common.serialization.Serializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.boot.kafka.autoconfigure.ConcurrentKafkaListenerContainerFactoryConfigurer;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.kafka.support.ExponentialBackOffWithMaxRetries;
import org.springframework.kafka.support.serializer.DelegatingByTypeSerializer;
import org.springframework.kafka.support.serializer.ErrorHandlingDeserializer;
import org.springframework.kafka.support.serializer.JacksonJsonDeserializer;
import org.springframework.kafka.support.serializer.JacksonJsonSerializer;

/**
 * Builds a listener container factory for one consuming module, with the guarantees from 5.3 and
 * 6.1: - its OWN type mapping (logical name → the module's message class) - types the module
 * doesn't handle are skipped BEFORE deserialization: a new event on a shared topic never breaks an
 * existing consumer - blocking retries with exponential backoff; non-retryable errors go straight
 * to the DLT - DLT keeps the original partition; poison pills keep their original bytes
 */
@Slf4j
public class ReliableConsumers {

  static final String TYPE_HEADER = "__TypeId__";

  /**
   * @param types            logical type name → message class this module deserializes
   * @param deadLetterSuffix appended to the source topic, e.g. ".payments.dlt"
   * @param notRetryable     exceptions that can never succeed on retry
   */
  public record Settings(Map<String, Class<?>> types, String deadLetterSuffix,
                         List<Class<? extends Exception>> notRetryable) {

    public Settings {
      types = Map.copyOf(types);
      notRetryable = List.copyOf(notRetryable);
    }
  }

  private ReliableConsumers() {
  }

  public static ConcurrentKafkaListenerContainerFactory<Object, Object> containerFactory(
      ConcurrentKafkaListenerContainerFactoryConfigurer configurer,
      ConsumerFactory<Object, Object> bootConsumers,
      ProducerFactory<Object, Object> bootProducers,
      Settings settings) {
    var factory = new ConcurrentKafkaListenerContainerFactory<Object, Object>();
    // spring.kafka.listener.* (concurrency, ack mode...) as in Boot's default factory
    configurer.configure(factory, consumerFactory(bootConsumers, settings.types()));
    // Types this module doesn't handle: dropped, and their offset committed (ackDiscarded)
    factory.setRecordFilterStrategy(record -> record.value() instanceof IgnoredMessage);
    factory.setAckDiscarded(true);
    factory.setCommonErrorHandler(errorHandler(deadLetterTemplate(bootProducers), settings));
    return factory;
  }

  /** Same partitions as the source topics (3): the recoverer keeps the original partition. */
  public static NewTopic deadLetterTopic(String name) {
    return TopicBuilder.name(name).partitions(3).replicas(1).build();
  }

  private static ConsumerFactory<Object, Object> consumerFactory(
      ConsumerFactory<Object, Object> boot, Map<String, Class<?>> types) {
    String mapping = types.entrySet().stream()
        .map(entry -> entry.getKey() + ":" + entry.getValue().getName())
        .collect(joining(","));
    String trustedPackages = types.values().stream()
        .map(Class::getPackageName).distinct().collect(joining(","));

    var json = new ErrorHandlingDeserializer<Object>(new JacksonJsonDeserializer<>());
    json.configure(Map.of(
        "spring.json.type.mapping", mapping,
        "spring.json.trusted.packages", trustedPackages), false);

    Deserializer<Object> keys = (_, data) -> data == null ? null : new String(data, UTF_8);
    Deserializer<Object> values = new HandledTypesDeserializer(types.keySet(), json);
    // Boot's connection settings, our deserializers. false: don't let Boot's global
    // spring.json.* consumer properties reconfigure them
    return new DefaultKafkaConsumerFactory<>(boot.getConfigurationProperties(), keys, values, false);
  }

  private static DefaultErrorHandler errorHandler(KafkaTemplate<String, Object> dltTemplate,
      Settings settings) {
    var recoverer = new DeadLetterPublishingRecoverer(dltTemplate,
        (record, _) -> new TopicPartition(record.topic() + settings.deadLetterSuffix(),
            record.partition()));

    // 3 retries: 1s, 2s, 4s → at most ~7s blocking one partition
    var backOff = new ExponentialBackOffWithMaxRetries(3);
    backOff.setInitialInterval(1_000);
    backOff.setMultiplier(2.0);
    backOff.setMaxInterval(4_000);

    var handler = new DefaultErrorHandler(recoverer, backOff);
    settings.notRetryable().forEach(handler::addNotRetryableExceptions);
    handler.setRetryListeners((record, ex, attempt) ->
        log.warn("Delivery attempt {} failed for {}-{}@{}: {}", attempt, record.topic(),
            record.partition(), record.offset(), rootMessage(ex)));
    return handler;
  }

  /** byte[] (poison pill) unchanged; objects as JSON without a new type header. */
  private static KafkaTemplate<String, Object> deadLetterTemplate(
      ProducerFactory<Object, Object> boot) {
    var json = new JacksonJsonSerializer<>();
    json.setAddTypeInfo(false);

    Map<Class<?>, Serializer<?>> delegates = new LinkedHashMap<>();
    delegates.put(byte[].class, new ByteArraySerializer());
    delegates.put(Object.class, json);

    var producerFactory = new DefaultKafkaProducerFactory<String, Object>(
        boot.getConfigurationProperties(), new StringSerializer(),
        new DelegatingByTypeSerializer(delegates, true), false);
    return new KafkaTemplate<>(producerFactory);
  }

  private static String rootMessage(Exception ex) {
    Throwable root = ex;
    while (root.getCause() != null) {
      root = root.getCause();
    }
    return root.getClass().getSimpleName() + ": " + root.getMessage();
  }

}
