/**
 * Notifications: tells buyers what happened to their orders. Reads integration events from
 * Kafka with its OWN message types: it depends on no other module's code.
 */
@ApplicationModule(displayName = "Notifications", allowedDependencies = {"shared :: kafka"})
package io.moji.conference.notifications;

import org.springframework.modulith.ApplicationModule;