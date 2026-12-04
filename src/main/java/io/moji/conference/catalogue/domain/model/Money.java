package io.moji.conference.catalogue.domain.model;

import io.moji.conference.catalogue.domain.exception.CatalogueException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/** Amount in euros, with exactly two decimals. */
public record Money(BigDecimal amount) {

  public Money {
    Objects.requireNonNull(amount, "Amount must not be null");
    if (amount.signum() < 0) {
      throw new CatalogueException("Amount must not be negative: " + amount);
    }
    try {
      amount = amount.setScale(2, RoundingMode.UNNECESSARY);
    } catch (ArithmeticException e) {
      throw new CatalogueException("Amount must have at most two decimals: " + amount);
    }
  }

  public static Money of(String amount) {
    return new Money(new BigDecimal(amount));
  }
}
