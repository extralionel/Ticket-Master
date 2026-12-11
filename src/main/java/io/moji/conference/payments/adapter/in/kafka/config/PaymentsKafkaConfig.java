package io.moji.conference.payments.adapter.in.kafka.config;

import io.moji.conference.payments.adapter.in.kafka.message.PaymentRequestedMessage;
import io.moji.conference.shared.kafka.ReliableConsumers;
import io.moji.conference.shared.kafka.ReliableConsumers.Settings;
import java.util.List;
import java.util.Map;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.boot.kafka.autoconfigure.ConcurrentKafkaListenerContainerFactoryConfigurer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.ProducerFactory;

@Configuration
public class PaymentsKafkaConfig {

  public static final String CONTAINER_FACTORY = "paymentsListenerFactory";
  private static final String DLT_SUFFIX = ".payments.dlt";

  /** The topic payments OWNS (it publishes there through its outbox) */
  @Bean
  NewTopic paymentEventsTopic() {
    return TopicBuilder.name("ticketflow.payments.v1").partitions(3).replicas(1).build();
  }

  @Bean
  NewTopic paymentsDeadLetterTopic() {
    return ReliableConsumers.deadLetterTopic("ticketflow.orders.v1" + DLT_SUFFIX);
  }

  @Bean(name = CONTAINER_FACTORY)
  ConcurrentKafkaListenerContainerFactory<Object, Object> paymentsListenerFactory(
      ConcurrentKafkaListenerContainerFactoryConfigurer configurer,
      ConsumerFactory<Object, Object> consumerFactory,
      ProducerFactory<Object, Object> producerFactory) {
    return ReliableConsumers.containerFactory(configurer, consumerFactory, producerFactory,
        new Settings(
            // Only this type: orderPlaced, orderCancelled... on the same topic are skipped
            Map.of("paymentRequested", PaymentRequestedMessage.class),
            DLT_SUFFIX,
            // A bad amount/currency will never become valid on retry
            List.of(IllegalArgumentException.class)));
  }
}