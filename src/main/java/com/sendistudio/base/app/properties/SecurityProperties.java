package com.sendistudio.base.app.properties;

import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Validated
@ConfigurationProperties("application.security")
public class SecurityProperties {

    /** STATELESS (JWT, no server session) or IF_REQUIRED (server session); decided once at project start. */
    private SessionCreationPolicy sessionPolicy = SessionCreationPolicy.STATELESS;

    private Cors cors = new Cors();

    private RateLimit rateLimit = new RateLimit();

    @Valid
    private Jwt jwt = new Jwt();

    @Getter
    @Setter
    public static class Cors {
        /** Browser origins (scheme://host[:port]) allowed to call the API (CORS_ALLOWED_ORIGINS). */
        private List<String> allowedOrigins = List.of();
    }

    @Getter
    @Setter
    public static class RateLimit {
        private boolean enabled = true;
    }

    /** HS256 signing secrets; 32 characters (256 bits) is the minimum the algorithm accepts. */
    @Getter
    @Setter
    public static class Jwt {
        @Size(min = 32)
        private String accessSecret = "";

        @Size(min = 32)
        private String refreshSecret = "";

        @Size(min = 32)
        private String forgotPasswordSecret = "";
    }
}
