package io.moji.conference.catalogue.adapter.in.web;

import io.moji.conference.catalogue.application.port.in.command.Actor;
import java.util.UUID;
import lombok.NoArgsConstructor;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

@NoArgsConstructor
public class Actors {

  public static Actor from(JwtAuthenticationToken authentication) {
    UUID userId = UUID.fromString(authentication.getToken().getSubject());
    boolean admin = authentication.getAuthorities().stream()
        .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));
    return new Actor(userId, admin);
  }

}
