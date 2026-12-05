package io.moji.conference.config;

import io.moji.conference.ConferenceApplication;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.modulith.core.ApplicationModules;
import org.springframework.modulith.docs.Documenter;
import org.springframework.stereotype.Component;

/**
 * Replaces the usual Modulith test: checks the module rules on every local startup.
 * If a module uses another module's internals, the application refuses to start.
 */
@Component
@Profile("local")
class ModuleStructureVerifier implements ApplicationRunner {

  private static final Logger log = LoggerFactory.getLogger(ModuleStructureVerifier.class);

  @Override
  public void run(ApplicationArguments args) {
    ApplicationModules modules = ApplicationModules.of(ConferenceApplication.class);
    log.info("Application modules:\n{}", modules);

    modules.verify();  // throws Violations: an exception here stops the startup

    new Documenter(modules).writeDocumentation();  // writes to target/spring-modulith-docs
    log.info("Module structure verified, documentation written to target/spring-modulith-docs");
  }
}