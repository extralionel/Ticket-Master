package io.moji.conference.orders.domain.model;

import io.moji.conference.orders.domain.exception.OrderException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public record Money(BigDecimal amount) {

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

}
