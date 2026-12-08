package io.moji.conference.config.security;

import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

/**
 * Keycloak puts realm roles in {"realm_access": {"roles": [...]}}. Spring's default only reads
 * the "scope" claim, so without this converter hasRole(...) would never match anything.
 * "buyer" becomes ROLE_BUYER, the prefix hasRole("BUYER") expects.
 */
public final class KeycloakRealmRolesConverter implements Converter<Jwt, Collection<GrantedAuthority>> {

  @Override
  public Collection<GrantedAuthority> convert(Jwt jwt) {
    Map<String, Object> realmAccess = jwt.getClaimAsMap("realm_access");
    if (realmAccess == null || !(realmAccess.get("roles") instanceof Collection<?> roles)) {
      return List.of();
    }
    return roles.stream()
        .map(Object::toString)
        .map(role -> "ROLE_" + role.toUpperCase(Locale.ROOT).replace('-', '_'))
        .<GrantedAuthority>map(SimpleGrantedAuthority::new)
        .toList();
  }
}