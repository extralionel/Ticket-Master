package io.moji.conference.orders.domain.model;

import io.moji.conference.orders.domain.exception.OrderException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/** Amount in euros with two decimals. The orders module's own copy: see ADR on shared kernel. */
public record Money(BigDecimal amount) {

  public static final Money ZERO = new Money(BigDecimal.ZERO);

  public Money {
    Objects.requireNonNull(amount, "Amount must not be null");
    if (amount.signum() < 0) {
      throw new OrderException("Amount must not be negative: " + amount);
    }
    try {
      amount = amount.setScale(2, RoundingMode.UNNECESSARY);
    } catch (ArithmeticException e) {
      throw new OrderException("Amount must have at most two decimals: " + amount);
    }
  }

  public static Money of(String amount) {
    return new Money(new BigDecimal(amount));
  }

  public Money plus(Money other) {
    return new Money(amount.add(other.amount));
  }

  public Money times(int multiplier) {
    return new Money(amount.multiply(BigDecimal.valueOf(multiplier)));
  }
}