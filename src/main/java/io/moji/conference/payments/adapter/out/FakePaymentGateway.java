package io.moji.conference.payments.adapter.out.gateway;

import io.moji.conference.payments.application.exception.TransientGatewayFailure;
import io.moji.conference.payments.application.port.out.PaymentGateway;
import io.moji.conference.payments.domain.ChargeResult;
import io.moji.conference.payments.domain.ChargeResult.Approved;
import io.moji.conference.payments.domain.ChargeResult.Declined;
import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Behaves like a real PSP for the cases we care about:
 * - tok_visa → approved; tok_declined → declined
 * - tok_flaky → the first 2 calls time out, the 3rd is approved
 * - the idempotency key: a repeated call returns the stored result WITHOUT charging again.
 *   A failed (thrown) call stores nothing: computeIfAbsent doesn't keep a mapping on exception
 */
@Slf4j
@Component
public class FakePaymentGateway implements PaymentGateway {

  private static final int FLAKY_FAILURES = 2;

  private final Map<String, ChargeResult> charges = new ConcurrentHashMap<>();
  private final Map<String, AtomicInteger> attempts = new ConcurrentHashMap<>();

  @Override
  public ChargeResult charge(String idempotencyKey, BigDecimal amount, String currency,
      String cardToken) {
    ChargeResult existing = charges.get(idempotencyKey);
    if (existing != null) {
      log.info("GATEWAY key={} already charged: returning stored result", idempotencyKey);
      return existing;
    }
    return charges.computeIfAbsent(idempotencyKey,
        key -> decide(key, amount, currency, cardToken));
  }

  private ChargeResult decide(String key, BigDecimal amount, String currency, String cardToken) {
    ChargeResult result = switch (cardToken) {
      case "tok_visa" -> approve();
      case "tok_declined" -> new Declined("Card declined by issuer");
      case "tok_flaky" -> {
        int attempt = attempts.computeIfAbsent(key, _ -> new AtomicInteger()).incrementAndGet();
        if (attempt <= FLAKY_FAILURES) {
          throw new TransientGatewayFailure("Gateway timeout (attempt " + attempt + ")");
        }
        yield approve();
      }
      default -> new Declined("Unknown card token");
    };
    log.info("GATEWAY CHARGE key={} amount={} {} → {}", key, amount, currency, result);
    return result;
  }

  private static Approved approve() {
    return new Approved("pay_" + UUID.randomUUID().toString().replace("-", "").substring(0, 16));
  }
}