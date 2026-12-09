package io.moji.conference.orders.application.port.in.query;

import io.moji.conference.orders.application.port.in.command.Actor;
import io.moji.conference.orders.domain.Order;
import io.moji.conference.orders.domain.id.OrderId;

public interface GetOrderQuery {
  Order getOrder(OrderId id, Actor actor);
}
