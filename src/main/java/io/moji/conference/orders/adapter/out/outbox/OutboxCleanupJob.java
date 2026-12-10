package io.moji.conference.orders.adapter.out.outbox;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Deletes old outbox rows. Debezium reads the WAL, not the table: once a row is committed the
 * event is in the log, so the row is only kept for debugging/auditing for a while.
 *
 * <p>Lives next to the writer, not in adapter/in/scheduling: it isn't a business use case,
 * it's housekeeping of this adapter's own table. The connector skips DELETEs
 * (skipped.operations), so these deletes never reach Kafka.
 */
@Slf4j
@Component
public class OutboxCleanupJob {

  private final JdbcClient jdbc;
  private final Duration retention;

  public OutboxCleanupJob(JdbcClient jdbc,
      @Value("${ticketflow.orders.outbox-retention:P7D}") Duration retention) {
    this.jdbc = jdbc;
    this.retention = retention;
  }

  @Scheduled(fixedDelayString = "${ticketflow.orders.outbox-cleanup-interval:PT1H}",
      initialDelayString = "${ticketflow.orders.outbox-cleanup-interval:PT1H}")
  void deleteOldRows() {
    OffsetDateTime cutoff = OffsetDateTime.now(ZoneOffset.UTC).minus(retention);
    int deleted = jdbc.sql("DELETE FROM outbox WHERE occurred_at < :cutoff")
        .param("cutoff", cutoff)
        .update();
    if (deleted > 0) {
      log.info("Outbox cleanup: {} rows older than {} deleted", deleted, retention);
    }
  }
}