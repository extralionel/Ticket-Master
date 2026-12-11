package io.moji.conference.orders.application.port.in.usecase;

import io.moji.conference.orders.application.port.in.command.RequestPaymentCommand;
import io.moji.conference.orders.domain.Order;

public interface RequestPaymentUseCase {
  Order requestPayment(RequestPaymentCommand command);
}