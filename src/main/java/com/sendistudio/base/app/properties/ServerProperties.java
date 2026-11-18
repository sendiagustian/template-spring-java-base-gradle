package com.sendistudio.base.app.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@ConfigurationProperties(prefix = "sendistudio.server")
public class ServerProperties {
    private Env local = new Env();
    private Env staging = new Env();
    private Env prod = new Env();

    @Getter
    @Setter
    public static class Env {
        private String address = "0.0.0.0";
        private String host = "";
        private String port = "";
    }
}
