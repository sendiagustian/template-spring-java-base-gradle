package com.sendistudio.base.app.configs;

import java.time.Instant;
import java.util.Optional;

import org.springframework.boot.hibernate.autoconfigure.HibernatePropertiesCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.auditing.DateTimeProvider;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

import com.sendistudio.base.app.properties.DatabaseEngine;

/*
 * Auditing stamps created_at/updated_at with Instant.now(), which is UTC by definition, so the stored value never
 * depends on the server's zone. The dialect is forced only for engines Hibernate cannot detect on its own (SQLite).
 */
@Configuration
@EnableJpaAuditing(dateTimeProviderRef = "utcDateTimeProvider")
public class JpaConfig {

    @Bean
    DateTimeProvider utcDateTimeProvider() {
        return () -> Optional.of(Instant.now());
    }

    @Bean
    HibernatePropertiesCustomizer dialectCustomizer(DatabaseEngine engine) {
        return properties -> {
            if (engine.getDialectClass() != null) {
                properties.put("hibernate.dialect", engine.getDialectClass());
            }
        };
    }
}
