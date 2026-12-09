package io.moji.conference.catalogue.adapter.in.web.exception;

import io.moji.conference.catalogue.application.exception.EventAccessDeniedException;
import io.moji.conference.catalogue.application.exception.EventNotFoundException;
import io.moji.conference.catalogue.application.exception.VenueNotFoundException;
import io.moji.conference.catalogue.domain.exception.CatalogueException;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Catalogue errors only, for catalogue controllers only. Everything else: GlobalExceptionHandler. */
@Order(0)
@RestControllerAdvice(basePackages = "io.moji.conference.catalogue")
public class CatalogueExceptionHandler {

  // 404: the resource does not exist
  @ExceptionHandler({EventNotFoundException.class, VenueNotFoundException.class})
  ProblemDetail handleNotFound(RuntimeException ex) {
    ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
    problem.setTitle("Resource not found");
    return problem;
  }

  // 409: the request is valid, but the current state of the resource does not allow it
  @ExceptionHandler(CatalogueException.class)
  ProblemDetail handleBusinessRule(CatalogueException ex) {
    ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
    problem.setTitle("Business rule violated");
    return problem;
  }

  // 403: authenticated organizer, but not this event's organizer
  @ExceptionHandler(EventAccessDeniedException.class)
  ProblemDetail handleAccessDenied(EventAccessDeniedException ex) {
    ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, ex.getMessage());
    problem.setTitle("Forbidden");
    return problem;
  }
}