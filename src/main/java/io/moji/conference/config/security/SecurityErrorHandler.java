package io.moji.conference.config.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerExceptionResolver;

/**
 * Security errors happen in the filter chain, BEFORE any controller runs, so
 * @RestControllerAdvice never sees them on its own. This hands them to Spring MVC's
 * exception resolver, so GlobalExceptionHandler turns them into Problem Details.
 * Only unscoped advices apply (there is no controller), which is what we want.
 */
@Component
class SecurityErrorHandler implements AuthenticationEntryPoint, AccessDeniedHandler {

  private final HandlerExceptionResolver resolver;

  SecurityErrorHandler(@Qualifier("handlerExceptionResolver") HandlerExceptionResolver resolver) {
    this.resolver = resolver;
  }

  // 401: no token, or an invalid one (expired, tampered, wrong issuer)
  @Override
  public void commence(HttpServletRequest request, HttpServletResponse response,
      AuthenticationException exception) {
    resolver.resolveException(request, response, null, exception);
  }

  // 403: a valid token, but without the required role
  @Override
  public void handle(HttpServletRequest request, HttpServletResponse response,
      AccessDeniedException exception) {
    resolver.resolveException(request, response, null, exception);
  }
}