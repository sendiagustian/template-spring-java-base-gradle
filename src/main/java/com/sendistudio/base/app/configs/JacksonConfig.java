package com.sendistudio.base.app.configs;

import java.time.Instant;
import java.util.TimeZone;

import org.springframework.boot.jackson.autoconfigure.JsonMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.sendistudio.base.app.properties.AppProperties;

/*
 * Instants are stored as UTC and written to clients as ISO 8601 with the offset of application.timezone
 * (APP_TIMEZONE), e.g. 2026-10-20T09:00:00+07:00. Clients may send any ISO 8601 value with an offset;
 * it is read back to the same Instant.
 */
@Configuration
public class JacksonConfig {

    private static final String OFFSET_DATE_TIME = "yyyy-MM-dd'T'HH:mm:ssXXX";

    @Bean
    JsonMapperBuilderCustomizer instantOffsetFormat(AppProperties appProperties) {
        JsonFormat.Value format = JsonFormat.Value.forPattern(OFFSET_DATE_TIME)
                .withTimeZone(TimeZone.getTimeZone(appProperties.getTimezone()));
        return builder -> builder.withConfigOverride(Instant.class, override -> override.setFormat(format));
    }
}
