package io.moji.conference.orders.adapter.in.web;

import io.moji.conference.orders.adapter.in.web.dto.OrderResponse;
import io.moji.conference.orders.adapter.in.web.dto.PayOrderRequest;
import io.moji.conference.orders.adapter.in.web.dto.PlaceOrderRequest;
import io.moji.conference.orders.application.port.in.command.Actor;
import io.moji.conference.orders.application.port.in.command.RequestPaymentCommand;
import io.moji.conference.orders.application.port.in.query.GetOrderQuery;
import io.moji.conference.orders.application.port.in.query.ListOrdersQuery;
import io.moji.conference.orders.application.port.in.usecase.PlaceOrderUseCase;
import io.moji.conference.orders.application.port.in.usecase.RequestPaymentUseCase;
import io.moji.conference.orders.domain.Order;
import io.moji.conference.orders.domain.id.BuyerId;
import io.moji.conference.orders.domain.id.OrderId;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

@Validated
@RestController
@RequestMapping("/api/orders")
public class OrderController {
  private static final int MAX_LIST_SIZE = 100;

  private final RequestPaymentUseCase requestPayment;
  private final PlaceOrderUseCase placeOrderUseCase;
  private final GetOrderQuery getOrderQuery;
  private final ListOrdersQuery listOrdersQuery;

  public OrderController(RequestPaymentUseCase requestPayment, PlaceOrderUseCase placeOrderUseCase,
      GetOrderQuery getOrderQuery, ListOrdersQuery listOrdersQuery) {
    this.requestPayment = requestPayment;
    this.placeOrderUseCase = placeOrderUseCase;
    this.getOrderQuery = getOrderQuery;
    this.listOrdersQuery = listOrdersQuery;
  }

  @GetMapping("/{id}")
  public OrderResponse getOrderById(@PathVariable UUID id, JwtAuthenticationToken authentication) {
    return OrderResponse.from(getOrderQuery.getOrder(new OrderId(id), Actors.from(authentication)));
  }

  @PostMapping
  public ResponseEntity<OrderResponse> placeOrder(@Valid @RequestBody PlaceOrderRequest request,
      JwtAuthenticationToken authentication, UriComponentsBuilder builder) {
    BuyerId buyer = new BuyerId(Actors.from(authentication).userId());

    Order order = placeOrderUseCase.placeOrder(request.toCommand(buyer, Actors.email(authentication)));
    URI location = builder.path("/api/orders/{id}").buildAndExpand(order.getId().value()).toUri();
    return ResponseEntity.created(location).body(OrderResponse.from(order));
  }

  /**
   * 202 Accepted: the payment is requested, not done. The result arrives asynchronously;
   * the client follows Location (GET the order) until CONFIRMED or CANCELLED.
   */
  @PostMapping("/{id}/payment")
  public ResponseEntity<OrderResponse> pay(@PathVariable UUID id, @Valid @RequestBody
      PayOrderRequest request, JwtAuthenticationToken authentication, UriComponentsBuilder builder) {
    Order order = requestPayment.requestPayment(new RequestPaymentCommand(
        new OrderId(id), Actors.from(authentication), request.cardToken()));
    URI location = builder.path("/api/orders/{id}").buildAndExpand(id).toUri();

    return ResponseEntity.accepted()
        .location(location)
        .body(OrderResponse.from(order));
  }

  @GetMapping
  public List<OrderResponse> myOrders(@RequestParam(defaultValue = "20") int limit,
      JwtAuthenticationToken authentication) {
    BuyerId buyerId = new BuyerId(Actors.from(authentication).userId());
    int safeLimit = Math.clamp(limit, 1, MAX_LIST_SIZE);

    return listOrdersQuery.listOrders(buyerId, safeLimit).stream()
        .map(OrderResponse::from).toList();
  }

}
