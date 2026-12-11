/**
 * Payments: charges the buyer's card when an order asks for it and reports the result.
 * Talks to the rest of the system ONLY through Kafka (orders topic in, payments topic out):
 * no other module's code, so it can be extracted as a service in 6.4.
 */
@ApplicationModule(displayName = "Payments", allowedDependencies = {"shared::kafka"})
package io.moji.conference.payments;

import org.springframework.modulith.ApplicationModule;