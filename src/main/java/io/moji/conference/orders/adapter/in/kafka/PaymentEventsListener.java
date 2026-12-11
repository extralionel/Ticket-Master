package io.moji.conference.orders.adapter.in.kafka;

import io.moji.conference.orders.adapter.in.kafka.message.PaymentFailedMessage;
import io.moji.conference.orders.adapter.in.kafka.message.PaymentSucceededMessage;
import io.moji.conference.orders.application.port.in.usecase.HandlePaymentResultUseCase;
import io.moji.conference.orders.domain.id.OrderId;
import io.moji.conference.shared.kafka.MessageIds;
import java.util.Map;
import org.springframework.kafka.annotation.KafkaHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Headers;
import org.springframework.stereotype.Component;

@Component
@KafkaListener(topics = "ticketflow.payments.v1", groupId = "ticketflow-orders",
    containerFactory = OrdersKafkaConfig.CONTAINER_FACTORY)
public class PaymentEventsListener {

  private final HandlePaymentResultUseCase paymentResults;

  public PaymentEventsListener(HandlePaymentResultUseCase paymentResults) {
    this.paymentResults = paymentResults;
  }

  @KafkaHandler
  void on(PaymentSucceededMessage message, @Headers Map<String, Object> headers) {
    paymentResults.paymentSucceeded(MessageIds.from(headers), new OrderId(message.orderId()),
        message.reference());
  }

  @KafkaHandler
  void on(PaymentFailedMessage message, @Headers Map<String, Object> headers) {
    paymentResults.paymentFailed(MessageIds.from(headers), new OrderId(message.orderId()),
        message.reason());
  }

}
