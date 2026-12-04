package io.moji.conference.catalogue.adapter.in.web.exception;

import io.moji.conference.catalogue.application.exception.EventNotFoundException;
import io.moji.conference.catalogue.application.exception.VenueNotFoundException;
import io.moji.conference.catalogue.domain.exception.CatalogueException;
import java.util.Map;
import java.util.Objects;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@Slf4j
@RestControllerAdvice
public class CatalogueExceptionHandler extends ResponseEntityExceptionHandler {

  // 400: Bean Validation failed. Adds the list of invalid fields to the Problem Details body
  @Override
  protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
      HttpHeaders headers, HttpStatusCode status, WebRequest request) {
    ProblemDetail problem = ex.getBody();
    problem.setTitle("Invalid request");
    problem.setDetail("One or more fields are invalid");
    problem.setProperty("errors", ex.getBindingResult().getFieldErrors().stream()
        .map(error -> Map.of(
            "field", error.getField(),
            "message", Objects.requireNonNullElse(error.getDefaultMessage(), "is invalid")))
        .toList());
    return handleExceptionInternal(ex, problem, headers, status, request);
  }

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

  // 500: anything unexpected. Logged in full, but the client never sees internals
  @ExceptionHandler(Exception.class)
  ProblemDetail handleUnexpected(Exception ex) {
    log.error("Unexpected error", ex);
    ProblemDetail problem = ProblemDetail.forStatusAndDetail(
        HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred");
    problem.setTitle("Internal error");
    return problem;
  }
}
