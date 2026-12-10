package io.moji.conference.notifications.adapter.out.persistence;

import io.moji.conference.notifications.application.port.out.ProcessedMessages;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

@Component
public class JdbcProcessedMessages implements ProcessedMessages {

  private final JdbcClient jdbc;

  public JdbcProcessedMessages(JdbcClient jdbc) {
    this.jdbc = jdbc;
  }

  @Override
  public boolean markProcessed(UUID messageId, String consumer) {
    // ON CONFLICT DO NOTHING: a duplicate is a normal outcome, not an error. A plain INSERT
    // would throw, and in Postgres an error ABORTS the whole transaction
    int inserted = jdbc.sql("""
            INSERT INTO notifications_inbox (consumer, message_id)
            VALUES (:consumer, :messageId)
            ON CONFLICT DO NOTHING
            """)
        .param("consumer", consumer)
        .param("messageId", messageId)
        .update();
    return inserted == 1;
  }
}