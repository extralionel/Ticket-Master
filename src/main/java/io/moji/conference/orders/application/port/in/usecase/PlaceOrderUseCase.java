package io.moji.conference.orders.application.port.in.usecase;

import io.moji.conference.orders.application.port.in.command.PlaceOrderCommand;
import io.moji.conference.orders.domain.Order;

public interface PlaceOrderUseCase {
  Order placeOrder(PlaceOrderCommand command);
}
