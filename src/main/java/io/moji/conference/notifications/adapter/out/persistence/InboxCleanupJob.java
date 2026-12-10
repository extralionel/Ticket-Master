package io.moji.conference.notifications.adapter.out.persistence;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Forgets processed messages after the retention. It MUST be longer than any realistic
 * redelivery window (Debezium resends, DLT replays): after that, a duplicate looks new.
 */
@Slf4j
@Component
public class InboxCleanupJob {

  private final JdbcClient jdbc;
  private final Duration retention;

  public InboxCleanupJob(JdbcClient jdbc,
      @Value("${ticketflow.notifications.inbox-retention:P14D}") Duration retention) {
    this.jdbc = jdbc;
    this.retention = retention;
  }

  @Scheduled(fixedDelayString = "${ticketflow.notifications.inbox-cleanup-interval:PT1H}",
      initialDelayString = "${ticketflow.notifications.inbox-cleanup-interval:PT1H}")
  void deleteOldRows() {
    int deleted = jdbc.sql("DELETE FROM notifications_inbox WHERE processed_at < :cutoff")
        .param("cutoff", OffsetDateTime.now(ZoneOffset.UTC).minus(retention))
        .update();
    if (deleted > 0) {
      log.info("Inbox cleanup: {} rows older than {} deleted", deleted, retention);
    }
  }
}