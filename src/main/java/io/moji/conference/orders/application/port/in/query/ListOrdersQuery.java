package io.moji.conference.orders.application.port.in.query;

import io.moji.conference.orders.domain.Order;
import io.moji.conference.orders.domain.id.BuyerId;
import java.util.List;

public interface ListOrdersQuery {

  /** The buyer's most recent orders, newest first. */
  List<Order> listOrders(BuyerId buyerId, int limit);
}