package io.moji.conference.config.web;

import java.util.Map;
import java.util.Objects;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.server.resource.InvalidBearerTokenException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * Errors common to every module: Spring MVC errors (malformed JSON, bad UUIDs...), Bean Validation,
 * and the catch-all 500. Lowest precedence: each module's own handler goes first.
 */
@Order(Ordered.LOWEST_PRECEDENCE)
@RestControllerAdvice
class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

  private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

  // 401: who are you? No valid token. WWW-Authenticate tells the client how to authenticate
  // (RFC 6750), and whether the token it sent was the problem
  @ExceptionHandler(AuthenticationException.class)
  ResponseEntity<ProblemDetail> handleUnauthenticated(AuthenticationException ex) {
    ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED,
        "A valid access token is required");
    problem.setTitle("Unauthorized");
    String challenge = ex instanceof InvalidBearerTokenException
        ? "Bearer error=\"invalid_token\""
        : "Bearer";
    return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
        .header(HttpHeaders.WWW_AUTHENTICATE, challenge)
        .body(problem);
  }

  // 403: we know who you are, but you're not allowed to do this
  @ExceptionHandler(AccessDeniedException.class)
  ProblemDetail handleForbidden(AccessDeniedException ex) {
    ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN,
        "You don't have permission to perform this action");
    problem.setTitle("Forbidden");
    return problem;
  }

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

  // 500: anything no module handled. Logged in full, but the client never sees internals
  @ExceptionHandler(Exception.class)
  ProblemDetail handleUnexpected(Exception ex) {
    log.error("Unexpected error", ex);
    ProblemDetail problem = ProblemDetail.forStatusAndDetail(
        HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred");
    problem.setTitle("Internal error");
    return problem;
  }
}