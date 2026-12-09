package io.moji.conference.orders.adapter.in.web;

import io.moji.conference.orders.application.port.in.command.Actor;
import java.util.UUID;
import lombok.NoArgsConstructor;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

@NoArgsConstructor
public class Actors {

  static Actor from(JwtAuthenticationToken authentication) {
    UUID userId = UUID.fromString(authentication.getToken().getSubject());
    boolean admin = authentication.getAuthorities().stream()
        .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));
    return new Actor(userId, admin);
  }

  static String email(JwtAuthenticationToken authentication) {
    return authentication.getToken().getClaimAsString("email");
  }
}
