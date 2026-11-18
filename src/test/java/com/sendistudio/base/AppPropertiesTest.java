package com.sendistudio.base;

import java.time.ZoneId;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Configuration;
import org.springframework.test.context.ActiveProfiles;

import com.sendistudio.base.app.properties.AppProperties;

import lombok.RequiredArgsConstructor;

// binds properties only: no component scan, no database
@ActiveProfiles("local")
@RequiredArgsConstructor
@SpringBootTest(classes = AppPropertiesTest.Config.class, webEnvironment = SpringBootTest.WebEnvironment.NONE)
class AppPropertiesTest {

    private final AppProperties properties;

    @Test
    void bindsApplicationProperties() {
        Assertions.assertNotNull(properties.getName());
        Assertions.assertNotNull(properties.getVersion());
        Assertions.assertNotNull(properties.getContact().getName());
        Assertions.assertNotNull(properties.getContact().getEmail());
        Assertions.assertEquals(ZoneId.of("Asia/Jakarta"), properties.getTimezone());
    }

    @Configuration
    @EnableConfigurationProperties(AppProperties.class)
    static class Config {
    }
}
