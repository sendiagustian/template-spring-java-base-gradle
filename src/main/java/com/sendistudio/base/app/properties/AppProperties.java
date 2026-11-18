package com.sendistudio.base.app.properties;

import java.time.ZoneId;

import org.springframework.boot.context.properties.ConfigurationProperties;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@ConfigurationProperties("application")
public class AppProperties {

    private String version = "";
    private String name = "";
    private String desc = "";
    private Contact contact = new Contact();

    /** Zone used to present and interpret date-times for clients (APP_TIMEZONE); storage is always UTC. */
    private ZoneId timezone = ZoneId.of("UTC");

    @Getter
    @Setter
    public static class Contact {
        private String name = "";
        private String email = "";
    }
}
