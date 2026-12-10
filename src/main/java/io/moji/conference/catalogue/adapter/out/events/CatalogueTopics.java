package io.moji.conference.catalogue.adapter.out.events;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class CatalogueTopics {

  @Bean
  public NewTopic catalogueEventTopics() {
    return TopicBuilder.name("ticketflow.catalogue.v1")
        .partitions(3)
        .replicas(1)
        .build();
  }
}
