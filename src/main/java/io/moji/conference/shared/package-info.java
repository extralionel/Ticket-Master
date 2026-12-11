/**
 * Shared kernel: small technical building blocks that several modules use. No business logic,
 * and it depends on no module. When a module is extracted (6.4) this becomes a small library.
 */
@ApplicationModule(displayName = "Shared", allowedDependencies = {})
package io.moji.conference.shared;

import org.springframework.modulith.ApplicationModule;