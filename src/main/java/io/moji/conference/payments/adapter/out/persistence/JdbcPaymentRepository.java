package io.moji.conference.payments.adapter.out.persistence;

import io.moji.conference.payments.application.port.out.PaymentRepository;
import io.moji.conference.payments.domain.ChargeResult.Approved;
import io.moji.conference.payments.domain.ChargeResult.Declined;
import io.moji.conference.payments.domain.Payment;
import java.time.ZoneOffset;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

@Component
public class JdbcPaymentRepository implements PaymentRepository {

  private final JdbcClient jdbc;

  public JdbcPaymentRepository(JdbcClient jdbc) {
    this.jdbc = jdbc;
  }

  @Override
  public boolean existsForOrder(UUID orderId) {
    return jdbc.sql("SELECT EXISTS (SELECT 1 FROM payments WHERE order_id = :orderId)")
        .param("orderId", orderId)
        .query(Boolean.class)
        .single();
  }

  @Override
  public void save(Payment payment) {
    ResultColumns columns = switch (payment.result()) {
      case Approved a -> new ResultColumns("SUCCEEDED", a.reference(), null);
      case Declined d -> new ResultColumns("DECLINED", null, d.reason());
    };

    jdbc.sql("""
      INSERT INTO payments(id, order_id, amount, currency, status, gateway_reference, failure_reason, created_at)
      VALUES (:id, :orderId, :amount, :currency, :status, :reference, :reason, :createdAt)
      """)
        .param("id", payment.id())
        .param("orderId", payment.orderId())
        .param("amount", payment.amount())
        .param("currency", payment.currency())
        .param("status", columns.status())
        .param("reference", columns.reference())
        .param("reason", columns.reason())
        .param("createdAt", payment.createdAt().atOffset(ZoneOffset.UTC))
        .update();

  }

  private record ResultColumns(String status, String reference, String reason) {
  }
}
