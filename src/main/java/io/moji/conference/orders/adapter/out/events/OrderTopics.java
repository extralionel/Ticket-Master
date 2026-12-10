package io.moji.conference.orders.adapter.out.events;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class OrderTopics {

  @Bean
  public NewTopic orderEventsTopic() {
    return TopicBuilder.name("ticketflow.orders.v1")
        .partitions(3)
        .replicas(1)
        .build();
  }
}