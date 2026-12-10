package io.moji.conference.notifications.application.service;

import io.moji.conference.notifications.application.port.out.EmailSender;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class OrderNotifier {

  private final EmailSender email;

  public OrderNotifier(EmailSender email) {
    this.email = email;
  }

  public void orderReserved(UUID orderId, String to, BigDecimal total, Instant reservedUntil) {
    email.send(to, "Your tickets are reserved",
        "Order " + orderId + ": " + total + " EUR. Complete the payment before " + reservedUntil + ".");
  }

  public void orderCancelled(UUID orderId, String to, String reason) {
    email.send(to, "Your order was cancelled", "Order " + orderId + " was cancelled: " + reason + ".");
  }

  public void orderExpired(UUID orderId, String to) {
    email.send(to, "Your reservation expired",
        "Order " + orderId + " wasn't paid in time and its tickets were released.");
  }
}
