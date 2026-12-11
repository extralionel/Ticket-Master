@ApplicationModule(displayName = "Orders", allowedDependencies = {"catalogue::api",
    "catalogue::events", "inventory::api", "shared::kafka"})
package io.moji.conference.orders;

import org.springframework.modulith.ApplicationModule;