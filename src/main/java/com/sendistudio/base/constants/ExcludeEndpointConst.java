package com.sendistudio.base.constants;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import lombok.Getter;

/**
 * Central allow-lists used by SecurityConfig. A new public route is added to {@link #allExcludes} here, never in
 * SecurityConfig. {@link #csrfIgnored} is empty by design: exempting an endpoint from CSRF must be discussed first.
 */
@Getter
@Component
public class ExcludeEndpointConst {

    /** Infrastructure endpoints: public, and documented in the "system" Scalar group. */
    public static final List<String> SYSTEM_ENDPOINTS = List.of(
            "/api/service-check",
            "/api/database-check",
            "/api/csrf-token");

    private final List<String> allExcludes = new ArrayList<>();

    private final List<String> csrfIgnored = new ArrayList<>();

    public ExcludeEndpointConst() {
        // Scalar UI & OpenAPI spec
        allExcludes.add("/api/docs");
        allExcludes.add("/api/docs/**");
        allExcludes.add("/v3/api-docs");
        allExcludes.add("/v3/api-docs/**");

        // Static resources (served by ApiDocsRedirectController at root)
        allExcludes.add("/favicon.ico");
        allExcludes.add("/favicon.svg");

        allExcludes.addAll(SYSTEM_ENDPOINTS);
    }
}
