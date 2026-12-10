package io.moji.conference.config;

import com.zaxxer.hikari.HikariDataSource;
import java.net.URI;
import java.util.Set;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/**
 * The "local" profile loads sample data (R__sample_data.sql). It is also the DEFAULT profile,
 * so forgetting SPRING_PROFILES_ACTIVE=prod in production would activate it against the real
 * database. This guard refuses to start if "local" is active and the database is not local.
 * It runs when the connection pool is created: before Flyway, before any query.
 */
@Configuration
@Profile("local")
class LocalProfileGuard {

  private static final Set<String> LOCAL_HOSTS = Set.of("localhost", "127.0.0.1", "[::1]", "::1");

  // static: BeanPostProcessors are created very early, before other beans of this class
  @Bean
  static BeanPostProcessor localDatabaseGuard() {
    return new BeanPostProcessor() {
      @Override
      public Object postProcessAfterInitialization(Object bean, String beanName) {
        if (bean instanceof HikariDataSource dataSource) {
          checkIsLocal(dataSource.getJdbcUrl());
        }
        return bean;
      }
    };
  }

  static void checkIsLocal(String jdbcUrl) {
    if (jdbcUrl == null) {
      return;  // not configured yet (Docker Compose provides it later): nothing to check
    }
    // "jdbc:postgresql://host:5432/db" -> parse the part after "jdbc:" as a URI
    String host = URI.create(jdbcUrl.substring("jdbc:".length())).getHost();
    if (host == null || !LOCAL_HOSTS.contains(host)) {
      throw new IllegalStateException("""
          The 'local' profile is active, but the database is '%s', not a local one.
          'local' loads sample data. If this is a real environment, start the app with
          SPRING_PROFILES_ACTIVE=prod.""".formatted(host));
    }
  }
}