package io.moji.conference.orders.adapter.in.web;

import io.moji.conference.orders.adapter.in.web.dto.OrderResponse;
import io.moji.conference.orders.adapter.in.web.dto.PlaceOrderRequest;
import io.moji.conference.orders.application.port.in.query.GetOrderQuery;
import io.moji.conference.orders.application.port.in.usecase.PlaceOrderUseCase;
import io.moji.conference.orders.domain.Order;
import io.moji.conference.orders.domain.id.OrderId;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

@Validated
@RestController
@RequestMapping("/api/orders")
public class OrderController {

  private final PlaceOrderUseCase placeOrderUseCase;
  private final GetOrderQuery getOrderQuery;

  public OrderController(PlaceOrderUseCase placeOrderUseCase, GetOrderQuery getOrderQuery) {
    this.placeOrderUseCase = placeOrderUseCase;
    this.getOrderQuery = getOrderQuery;
  }

  @GetMapping("/{id}")
  public OrderResponse getOrderById(@PathVariable UUID id) {
    return OrderResponse.from(getOrderQuery.getOrder(new OrderId(id)));
  }

  @PostMapping
  public ResponseEntity<OrderResponse> placeOrder(@Valid @RequestBody PlaceOrderRequest request,
      UriComponentsBuilder builder) {
    Order order = placeOrderUseCase.placeOrder(request.toCommand());
    URI location = builder.path("/api/orders/{id}").buildAndExpand(order.getId().value()).toUri();
    return ResponseEntity.created(location).body(OrderResponse.from(order));
  }

}
