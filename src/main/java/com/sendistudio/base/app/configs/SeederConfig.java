package com.sendistudio.base.app.configs;

import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBooleanProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.sendistudio.base.app.helpers.SeederHelper;

/*
 * Seeds the database after startup (Flyway has already migrated it) when SEED_ENABLED=true. Off by default, so a
 * staging or production start never seeds by accident.
 */
@Configuration
public class SeederConfig {

    @Bean
    @ConditionalOnBooleanProperty("application.seeder.enabled")
    ApplicationRunner seedOnStartup(SeederHelper seeder) {
        return args -> seeder.seed();
    }
}
