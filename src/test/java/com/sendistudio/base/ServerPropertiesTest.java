package com.sendistudio.base;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Configuration;
import org.springframework.test.context.ActiveProfiles;

import com.sendistudio.base.app.properties.ServerProperties;

import lombok.RequiredArgsConstructor;

// binds properties only: no component scan, no database
@ActiveProfiles("local")
@RequiredArgsConstructor
@SpringBootTest(classes = ServerPropertiesTest.Config.class, webEnvironment = SpringBootTest.WebEnvironment.NONE)
class ServerPropertiesTest {

    private final ServerProperties server;

    @Test
    void everyProfileHasAPort() {
        Assertions.assertEquals("5050", server.getLocal().getPort());
        Assertions.assertEquals("8080", server.getStaging().getPort());
        Assertions.assertEquals("8000", server.getProd().getPort());
    }

    @Configuration
    @EnableConfigurationProperties(ServerProperties.class)
    static class Config {
    }
}
