package com.sendistudio.base.app.properties;

import org.jspecify.annotations.Nullable;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "database")
public class DatabaseProperties {

    // One engine for the whole project — all profiles use the same database engine
    private @Nullable DatabaseEngine engine;

    private Env local = new Env();
    private Env staging = new Env();
    private Env prod = new Env();

    @Getter
    @Setter
    public static class Env {
        private String url = "";
        private @Nullable String username;
        private @Nullable String password;
    }
}
