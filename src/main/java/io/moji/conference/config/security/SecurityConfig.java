package io.moji.conference.config.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
class SecurityConfig {

  @Bean
  public SecurityFilterChain api(HttpSecurity http, SecurityErrorHandler errors) throws Exception {
    http
        // Safe HERE: no cookies or sessions. The token travels in a header that a browser
        // never adds on its own, so a malicious site can't forge an authenticated request
        .csrf(csrf -> csrf.disable())
        .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        // First matching rule wins: most specific first, "deny by default" last
        .authorizeHttpRequests(auth -> auth
            .requestMatchers(HttpMethod.GET, "/api/events/**", "/api/venues/**").permitAll()
            .requestMatchers("/actuator/health", "/actuator/health/**").permitAll()
            .requestMatchers("/error").permitAll()  // otherwise a 500 or 404 would turn into 401
            .requestMatchers(HttpMethod.POST, "/api/venues/*/cancel-upcoming-events").hasRole("ADMIN")
            .requestMatchers(HttpMethod.POST, "/api/events/**", "/api/venues/**").hasRole("ORGANIZER")
            .requestMatchers("/api/orders/**").hasRole("BUYER")
            .requestMatchers("/actuator/**", "/api/lab/**").hasRole("ADMIN")
            .anyRequest().authenticated())
        .oauth2ResourceServer(oauth2 -> oauth2
            .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter()))
            .authenticationEntryPoint(errors)
            .accessDeniedHandler(errors))
        .exceptionHandling(exceptions -> exceptions
            .authenticationEntryPoint(errors)
            .accessDeniedHandler(errors));
    return http.build();
  }

  private static JwtAuthenticationConverter jwtAuthenticationConverter() {
    JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
    converter.setJwtGrantedAuthoritiesConverter(new KeycloakRealmRolesConverter());
    // The principal stays the "sub" claim: Keycloak's stable user id. Task 4.2 uses it
    return converter;
  }
}