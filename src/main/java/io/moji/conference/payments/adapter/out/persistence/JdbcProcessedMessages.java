package io.moji.conference.payments.adapter.out.persistence;

import io.moji.conference.payments.application.port.out.ProcessedMessages;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

@Component("paymentsProcessedMessages")
public class JdbcProcessedMessages implements ProcessedMessages {

  private final JdbcClient jdbc;

  public JdbcProcessedMessages(JdbcClient jdbc) {
    this.jdbc = jdbc;
  }

  @Override
  public boolean markProcessed(UUID messageId, String consumer) {
    return jdbc.sql("""
            INSERT INTO payments_inbox (consumer, message_id) VALUES (:consumer, :messageId)
            ON CONFLICT DO NOTHING
            """)
        .param("consumer", consumer)
        .param("messageId", messageId)
        .update() == 1;
  }
}