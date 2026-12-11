package io.moji.conference.orders.adapter.in.kafka;

import io.moji.conference.orders.adapter.in.kafka.message.PaymentFailedMessage;
import io.moji.conference.orders.adapter.in.kafka.message.PaymentSucceededMessage;
import io.moji.conference.orders.application.exception.OrderNotFoundException;
import io.moji.conference.orders.domain.exception.OrderException;
import io.moji.conference.shared.kafka.ReliableConsumers;
import io.moji.conference.shared.kafka.ReliableConsumers.Settings;
import java.util.List;
import java.util.Map;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.boot.kafka.autoconfigure.ConcurrentKafkaListenerContainerFactoryConfigurer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.ProducerFactory;

@Configuration
public class OrdersKafkaConfig {

  public static final String CONTAINER_FACTORY = "ordersListenerFactory";

  private static final String DLT_SUFFIX = ".orders.dlt";

  @Bean
  public NewTopic ordersDeadLetterTopic() {
    return ReliableConsumers.deadLetterTopic("ticketflow.payments.v1" + DLT_SUFFIX);
  }

  @Bean(CONTAINER_FACTORY)
  public ConcurrentKafkaListenerContainerFactory<Object, Object> ordersListenerFactory(
      ConcurrentKafkaListenerContainerFactoryConfigurer configurer,
      ConsumerFactory<Object, Object> consumerFactory,
      ProducerFactory<Object, Object> producerFactory) {
    return ReliableConsumers.containerFactory(configurer, consumerFactory, producerFactory, new Settings(
        Map.of("paymentSucceeded", PaymentSucceededMessage.class,
            "paymentFailed", PaymentFailedMessage.class),
        DLT_SUFFIX,
        // A payment result for an order in the wrong state will never apply on retry.
        // 6.1: it goes to the DLT. 6.2 turns the important case into a refund
        List.of(OrderException.class, OrderNotFoundException.class)));
  }
}
