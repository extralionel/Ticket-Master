package io.moji.conference.notifications.adapter.in.kafka;

import io.moji.conference.notifications.application.exception.PermanentNotificationFailure;
import java.util.LinkedHashMap;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.serialization.ByteArraySerializer;
import org.apache.kafka.common.serialization.Serializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.boot.kafka.autoconfigure.ConcurrentKafkaListenerContainerFactoryConfigurer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.kafka.support.ExponentialBackOffWithMaxRetries;
import org.springframework.kafka.support.serializer.DelegatingByTypeSerializer;
import org.springframework.kafka.support.serializer.JacksonJsonSerializer;

/**
 * Error handling for the notifications consumer only: its own container factory, not a global
 * CommonErrorHandler bean (Boot would apply that one to EVERY listener in the app).
 *
 * <p>Blocking retries: the failed record is re-delivered in place and the partition waits, so
 * order per key is preserved. After the last retry, or immediately for non-retryable errors,
 * the record goes to {@code <topic>.dlt} and the consumer moves on.
 */
@Slf4j
@Configuration
public class NotificationsKafkaConfig {

  public static final String CONTAINER_FACTORY = "notificationsListenerFactory";
  private static final String DLT_SUFFIX = ".dlt";

  @Bean
  NewTopic ordersDeadLetterTopic() {
    // Same partitions as the source: the recoverer keeps the original partition
    return TopicBuilder.name("ticketflow.orders.v1" + DLT_SUFFIX)
        .partitions(3)
        .replicas(1)
        .build();
  }

  @Bean(name = CONTAINER_FACTORY)
  ConcurrentKafkaListenerContainerFactory<Object, Object> notificationsListenerFactory(
      ConcurrentKafkaListenerContainerFactoryConfigurer configurer,
      ConsumerFactory<Object, Object> consumerFactory,
      ProducerFactory<Object, Object> producerFactory) {
    var factory = new ConcurrentKafkaListenerContainerFactory<Object, Object>();
    // Everything from spring.kafka.* (concurrency, ack mode...) as in Boot's default factory
    configurer.configure(factory, consumerFactory);
    factory.setCommonErrorHandler(errorHandler(deadLetterTemplate(producerFactory)));
    return factory;
  }

  private DefaultErrorHandler errorHandler(KafkaTemplate<String, Object> dltTemplate) {
    var recoverer = new DeadLetterPublishingRecoverer(dltTemplate,
        (record, _) -> new TopicPartition(record.topic() + DLT_SUFFIX, record.partition()));

    // 3 retries after the first attempt: 1s, 2s, 4s → worst case ~7s blocking the partition
    var backOff = new ExponentialBackOffWithMaxRetries(3);
    backOff.setInitialInterval(1_000);
    backOff.setMultiplier(2.0);
    backOff.setMaxInterval(4_000);

    var handler = new DefaultErrorHandler(recoverer, backOff);
    // Already non-retryable by default: DeserializationException, MessageConversionException,
    // ConversionException, MethodArgumentResolutionException, NoSuchMethodException,
    // ClassCastException. The classifier also looks at the causes, so our exception is found
    // even wrapped in ListenerExecutionFailedException
    handler.addNotRetryableExceptions(PermanentNotificationFailure.class);
    handler.setRetryListeners((record, ex, attempt) ->
        log.warn("Delivery attempt {} failed for {}-{}@{}: {}", attempt, record.topic(),
            record.partition(), record.offset(), rootMessage(ex)));
    return handler;
  }

  /**
   * The DLT gets two kinds of values:
   * - byte[]: a poison pill that never deserialized. It must go out UNCHANGED
   *   (Boot's template would JSON-encode it as a base64 string)
   * - a message object: it deserialized but processing failed. JSON, WITHOUT adding a type
   *   header: the recoverer copies the original headers, so __TypeId__ stays "orderPlaced"
   */
  private KafkaTemplate<String, Object> deadLetterTemplate(ProducerFactory<Object, Object> boot) {
    var json = new JacksonJsonSerializer<>();
    json.setAddTypeInfo(false);

    // LinkedHashMap: with assignable=true the first match wins, and byte[] is also an Object
    Map<Class<?>, Serializer<?>> delegates = new LinkedHashMap<>();
    delegates.put(byte[].class, new ByteArraySerializer());
    delegates.put(Object.class, json);

    // Same connection settings as Boot's producer, our own serializers. configureSerializers=false:
    // otherwise Boot's spring.json.* producer properties would be applied to our JSON serializer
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