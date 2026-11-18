package com.sendistudio.base.app.helpers;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/*
 * Placeholder that stops Spring Boot from creating an in-memory user with a generated password. JWT requests build
 * the principal from the token claims (JwtAuthFilter), so nothing is loaded here yet. Replace it with a repository
 * lookup when a username/password login is added.
 */
@Service
public class UserDetailsHelper implements UserDetailsService {

    @Override
    public UserDetails loadUserByUsername(String username) {
        throw new UsernameNotFoundException("Username/password login is not enabled");
    }
}
