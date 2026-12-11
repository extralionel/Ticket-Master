package io.moji.conference.orders.adapter.out.persistence;

import io.moji.conference.orders.application.port.out.ProcessedMessages;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

@Component
public class JdbcProcessedMessages implements ProcessedMessages {

  private final JdbcClient jdbc;

  public JdbcProcessedMessages(JdbcClient jdbc) {
    this.jdbc = jdbc;
  }


  // TODO Question: there is not a unique constraint on consumer and message_id?
  @Override
  public boolean markProcessed(UUID messageId, String consumer) {
    return jdbc.sql("""
            INSERT INTO orders_inbox (consumer, message_id) VALUES (:consumer, :messageId)
            ON CONFLICT DO NOTHING
            """)
        .param("consumer", consumer)
        .param("messageId", messageId)
        .update() == 1;
  }
}