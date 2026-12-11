package io.moji.conference.payments.adapter.in.kafka;

import io.moji.conference.payments.adapter.in.kafka.config.PaymentsKafkaConfig;
import io.moji.conference.payments.adapter.in.kafka.message.PaymentRequestedMessage;
import io.moji.conference.payments.application.port.in.command.ChargePaymentCommand;
import io.moji.conference.payments.application.port.in.usecase.ChargePaymentUseCase;
import io.moji.conference.shared.kafka.MessageIds;
import java.util.Map;
import org.springframework.kafka.annotation.KafkaHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Headers;
import org.springframework.stereotype.Component;

@Component
@KafkaListener(topics = "ticketflow.orders.v1", groupId = "ticketflow-payments",
    containerFactory = PaymentsKafkaConfig.CONTAINER_FACTORY)
public class PaymentRequestsListener {

  private final ChargePaymentUseCase chargePayment;

  public PaymentRequestsListener(ChargePaymentUseCase chargePayment) {
    this.chargePayment = chargePayment;
  }

  @KafkaHandler
  void on(PaymentRequestedMessage message, @Headers Map<String, Object> headers) {
    chargePayment.charge(new ChargePaymentCommand(MessageIds.from(headers), message.orderId(),
        message.amount(), message.currency(), message.cardToken()));
  }
}