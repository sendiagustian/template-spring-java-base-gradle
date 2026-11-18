package com.sendistudio.base.app.helpers;

import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;

/**
 * Resolves the active deployment profile: local (default), staging, or prod. Profile-specific blocks in
 * properties/*.yaml are picked through {@link #pick}, so a new profile is added in one place.
 */
@Component
@RequiredArgsConstructor
public class ProfileHelper {

    public static final String LOCAL = "local";
    public static final String STAGING = "staging";
    public static final String PROD = "prod";

    private final Environment env;

    public String active() {
        String[] profiles = env.getActiveProfiles();
        return profiles.length > 0 ? profiles[0] : LOCAL;
    }

    public boolean isLocal() {
        return LOCAL.equals(active());
    }

    public <T> T pick(T local, T staging, T prod) {
        return switch (active()) {
            case STAGING -> staging;
            case PROD -> prod;
            default -> local;
        };
    }
}
