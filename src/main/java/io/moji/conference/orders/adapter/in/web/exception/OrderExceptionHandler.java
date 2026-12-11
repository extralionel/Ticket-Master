package io.moji.conference.orders.adapter.in.web.exception;

import io.moji.conference.orders.application.exception.EventNotOnSaleException;
import io.moji.conference.orders.application.exception.NotEnoughTicketsException;
import io.moji.conference.orders.application.exception.OrderNotFoundException;
import io.moji.conference.orders.application.exception.TicketTypeNotAvailableException;
import io.moji.conference.orders.domain.exception.OrderException;
import io.moji.conference.orders.domain.exception.OrderStateException;
import org.springframework.core.annotation.Order;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Orders errors only, for orders controllers only. Everything else: GlobalExceptionHandler. */
@Order(0)
@RestControllerAdvice(basePackages = "io.moji.conference.orders")
public class OrderExceptionHandler {

  // 409: the order's current state doesn't allow it (pay twice, pay an expired reservation)
  @ExceptionHandler(OrderStateException.class)
  ProblemDetail handleOrderState(OrderStateException ex) {
    return problem(HttpStatus.CONFLICT, "Invalid order state", ex);
  }

  // 404: the order does not exist
  @ExceptionHandler(OrderNotFoundException.class)
  ProblemDetail handleNotFound(OrderNotFoundException ex) {
    return problem(HttpStatus.NOT_FOUND, "Order not found", ex);
  }

  // 422: the request names ticket types that don't exist for that event
  @ExceptionHandler(TicketTypeNotAvailableException.class)
  ProblemDetail handleTicketTypeNotAvailable(TicketTypeNotAvailableException ex) {
    return problem(HttpStatus.UNPROCESSABLE_CONTENT, "Ticket type not available", ex);
  }

  // 409: the event exists, but its current state doesn't allow buying
  @ExceptionHandler(EventNotOnSaleException.class)
  ProblemDetail handleNotOnSale(EventNotOnSaleException ex) {
    return problem(HttpStatus.CONFLICT, "Event not on sale", ex);
  }

  // 422: the order itself breaks a rule (7 tickets, duplicate lines), whatever the state
  @ExceptionHandler(OrderException.class)
  ProblemDetail handleOrderRule(OrderException ex) {
    return problem(HttpStatus.UNPROCESSABLE_CONTENT, "Order rule violated", ex);
  }

  // 409: not enough tickets left right now (depends on the current stock)
  @ExceptionHandler(NotEnoughTicketsException.class)
  ProblemDetail handleNotEnoughTickets(NotEnoughTicketsException ex) {
    return problem(HttpStatus.CONFLICT, "Not enough tickets", ex);
  }

  // 409: still conflicting after every retry (extreme contention). Tickets may be left:
  // the client can simply try again
  @ExceptionHandler(OptimisticLockingFailureException.class)
  ProblemDetail handleContention(OptimisticLockingFailureException ex) {
    ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,
        "Too many people are buying these tickets right now. Please try again.");
    problem.setTitle("High demand");
    return problem;
  }

  private static ProblemDetail problem(HttpStatus status, String title, RuntimeException ex) {
    ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, ex.getMessage());
    problem.setTitle(title);
    return problem;
  }
}