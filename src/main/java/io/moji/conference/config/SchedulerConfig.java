package io.moji.conference.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/** Turns on @Scheduled. Note: every instance of the app runs every scheduled job. */
@Configuration
@EnableScheduling
class SchedulingConfig {
}