@ApplicationModule(displayName = "Orders", allowedDependencies = {"catalogue::api", "catalogue::events", "inventory::api"})
package io.moji.conference.orders;

import org.springframework.modulith.ApplicationModule;