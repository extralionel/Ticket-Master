package io.moji.conference.notifications.application.service;

import io.moji.conference.notifications.application.port.out.EmailSender;
import io.moji.conference.notifications.application.port.out.ProcessedMessages;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class OrderNotifier {
  static final String CONSUMER = "order-notifications";

  private final EmailSender email;
  private final ProcessedMessages processed;

  public OrderNotifier(EmailSender email, ProcessedMessages processed) {
    this.email = email;
    this.processed = processed;
  }

  @Transactional
  public void orderReserved(UUID messageId, UUID orderId, String to, BigDecimal total, Instant reservedUntil) {
    if (isDuplicate(messageId)) {
      return;
    }

    email.send(to, "Your tickets are reserved",
        "Order " + orderId + ": " + total + " EUR. Complete the payment before " + reservedUntil + ".");
  }

  @Transactional
  public void orderConfirmed(UUID messageId, UUID orderId, String to, String paymentReference) {
    if (isDuplicate(messageId)) {
      return;
    }
    email.send(to, "Your tickets are confirmed",
        "Order " + orderId + " is paid (payment " + paymentReference + "). Enjoy the event!");
  }

  public void orderCancelled(UUID messageId, UUID orderId, String to, String reason) {
    if (isDuplicate(messageId)) {
      return;
    }

    email.send(to, "Your order was cancelled", "Order " + orderId + " was cancelled: " + reason + ".");
  }

  public void orderExpired(UUID messageId, UUID orderId, String to) {
    if (isDuplicate(messageId)) {
      return;
    }

    email.send(to, "Your reservation expired",
        "Order " + orderId + " wasn't paid in time and its tickets were released.");
  }

  private boolean isDuplicate(UUID messageId) {
    if (processed.markProcessed(messageId, CONSUMER)) {
      return false;
    }
    log.info("Message {} already processed by {}: duplicate, skipped", messageId, CONSUMER);
    return true;
  }
}
