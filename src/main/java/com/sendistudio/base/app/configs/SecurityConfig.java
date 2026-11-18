package com.sendistudio.base.app.configs;

import java.util.List;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfFilter;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import com.sendistudio.base.app.filters.CsrfCookieFilter;
import com.sendistudio.base.app.filters.JwtAuthFilter;
import com.sendistudio.base.app.handlers.JsonAccessDeniedHandler;
import com.sendistudio.base.app.handlers.JwtAuthenticationEntryPoint;
import com.sendistudio.base.app.properties.SecurityProperties;
import com.sendistudio.base.constants.ExcludeEndpointConst;

import lombok.RequiredArgsConstructor;

/*
 * Session policy comes from application.security.session-policy (decided at project start).
 * CSRF is on for every state-changing request: the token is the XSRF-TOKEN cookie, sent back in the
 * X-XSRF-TOKEN header. Clients without cookies read it from GET /api/csrf-token.
 * CORS is configured here, never left to the reverse proxy.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    public static final String CSRF_HEADER = "X-XSRF-TOKEN";

    private final JwtAuthFilter jwtAuthFilter;

    private final ExcludeEndpointConst excludeEndpoint;

    private final JwtAuthenticationEntryPoint authenticationEntryPoint;

    private final JsonAccessDeniedHandler accessDeniedHandler;

    private final SecurityProperties securityProperties;

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    // the JWT filter runs inside the security chain only, not a second time as a plain servlet filter
    @Bean
    FilterRegistrationBean<JwtAuthFilter> jwtAuthFilterRegistration(JwtAuthFilter filter) {
        FilterRegistrationBean<JwtAuthFilter> registration = new FilterRegistrationBean<>(filter);
        registration.setEnabled(false);
        return registration;
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.sessionManagement(session -> session.sessionCreationPolicy(securityProperties.getSessionPolicy()));
        // the default request cache would create a session for every unauthenticated request
        http.requestCache(cache -> cache.disable());

        CookieCsrfTokenRepository csrfRepository = CookieCsrfTokenRepository.withHttpOnlyFalse();
        csrfRepository.setHeaderName(CSRF_HEADER);
        http.csrf(csrf -> csrf
                .csrfTokenRepository(csrfRepository)
                .csrfTokenRequestHandler(new CsrfTokenRequestAttributeHandler())
                .ignoringRequestMatchers(excludeEndpoint.getCsrfIgnored().toArray(new String[0])));
        http.addFilterAfter(new CsrfCookieFilter(), CsrfFilter.class);

        http.authorizeHttpRequests(auth -> {
            auth.requestMatchers(excludeEndpoint.getAllExcludes().toArray(new String[0])).permitAll();
            auth.anyRequest().authenticated();
        });

        http.exceptionHandling(exception -> exception
                .authenticationEntryPoint(authenticationEntryPoint)
                .accessDeniedHandler(accessDeniedHandler));

        http.addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        http.headers(headers -> headers.frameOptions(frame -> frame.deny()));

        http.cors(cors -> cors.configurationSource(corsConfigurationSource()));

        return http.build();
    }

    private CorsConfigurationSource corsConfigurationSource() {
        List<String> origins = securityProperties.getCors().getAllowedOrigins();
        if (origins.contains("*")) {
            throw new IllegalStateException("CORS_ALLOWED_ORIGINS must list explicit origins, never \"*\"");
        }

        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(origins);
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("Authorization", "Content-Type", "Accept", "Accept-Language",
                CSRF_HEADER));
        configuration.setExposedHeaders(List.of("Retry-After"));
        // the XSRF-TOKEN cookie (and a session cookie when stateful) must travel with cross-origin calls
        configuration.setAllowCredentials(true);
        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
