package io.moji.conference.config.web;

import java.time.Duration;
import java.util.List;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
@EnableConfigurationProperties(CorsProperties.class)
public class CorsConfig {

  @Bean
  CorsConfigurationSource corsConfigurationSource(CorsProperties properties) {
    CorsConfiguration api = new CorsConfiguration();
    api.setAllowedOrigins(properties.allowedOrigins());           // exact origins, never "*"
    api.setAllowedMethods(List.of("GET", "POST", "OPTIONS"));      // only what the API uses
    api.setAllowedHeaders(List.of(HttpHeaders.AUTHORIZATION, HttpHeaders.CONTENT_TYPE));
    api.setExposedHeaders(List.of(HttpHeaders.LOCATION));          // so the browser can read it on 201
    // No cookies: the token travels in Authorization, which the frontend adds explicitly.
    // allowCredentials=true would let the browser send cookies cross-origin, a risk with no benefit
    api.setAllowCredentials(false);
    api.setMaxAge(Duration.ofHours(1));                            // browsers cache the preflight

    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/api/**", api);              // Actuator: never from a browser
    return source;
  }
}