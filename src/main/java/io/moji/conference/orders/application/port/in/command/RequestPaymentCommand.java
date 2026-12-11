package io.moji.conference.orders.application.port.in.command;

import io.moji.conference.orders.domain.id.OrderId;
import java.util.Objects;

public record RequestPaymentCommand(OrderId orderId, Actor actor, String cardToken) {

  public RequestPaymentCommand {
    Objects.requireNonNull(orderId, "orderId must not be null");
    Objects.requireNonNull(actor, "actor must not be null");
    Objects.requireNonNull(cardToken, "cardToken must not be null");
  }

  /** Never print the token: commands end up in logs and exception messages */
  @Override
  public String toString() {
    return "RequestPaymentCommand[orderId=" + orderId + ", actor=" + actor + ", cardToken=***]";
  }
}