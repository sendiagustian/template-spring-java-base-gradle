package com.sendistudio.base.data.models;

import java.util.Collection;
import java.util.List;

import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

/**
 * The authenticated principal, built from the JWT claims. Controllers take it with
 * {@code @AuthenticationPrincipal UserModel user} and pass {@link #id()} to the service, which scopes every owned
 * resource by it (IDOR protection). A JWT principal has no password.
 */
public record UserModel(String id, String username, @Nullable String role) implements UserDetails {

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        String value = role;
        if (value == null || value.isBlank()) {
            return List.of();
        }
        return List.of(new SimpleGrantedAuthority("ROLE_" + value.toUpperCase().replace(" ", "_")));
    }

    @Override
    public @Nullable String getPassword() {
        return null;
    }

    @Override
    public String getUsername() {
        return username;
    }
}
