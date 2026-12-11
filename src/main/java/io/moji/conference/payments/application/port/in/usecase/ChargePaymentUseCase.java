package io.moji.conference.payments.application.port.in.usecase;

import io.moji.conference.payments.application.port.in.command.ChargePaymentCommand;

public interface ChargePaymentUseCase {
  void charge(ChargePaymentCommand command);
}