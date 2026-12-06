package io.moji.conference.orders.adapter.in.web;

import io.moji.conference.orders.adapter.in.web.dto.PlaceOrderRequest;
import io.moji.conference.orders.application.port.in.query.GetOrderQuery;
import io.moji.conference.orders.application.port.in.usecase.PlaceOrderUseCase;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
  public ResponseEntity<?> getOrderById(@PathVariable UUID id) {

  }

  @PostMapping
  public ResponseEntity<?> placeOrder(@Valid @RequestBody PlaceOrderRequest request) {

  }

}
