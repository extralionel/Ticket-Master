package io.moji.conference.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.resilience.annotation.EnableResilientMethods;

/** Turns on Spring Framework 7's @Retryable and @ConcurrencyLimit. */
@Configuration
@EnableResilientMethods
class ResilienceConfig {
}