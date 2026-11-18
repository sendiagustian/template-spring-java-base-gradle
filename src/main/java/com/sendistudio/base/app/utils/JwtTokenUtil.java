package com.sendistudio.base.app.utils;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import javax.crypto.SecretKey;

import org.jspecify.annotations.Nullable;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

/**
 * Signs and verifies HS256 tokens. Each token type has its own secret, so a refresh or forgot-password token is never
 * accepted as an access token. Verification fails for a bad signature, a malformed token, or an expired one.
 */
public final class JwtTokenUtil {

    private JwtTokenUtil() {
    }

    static SecretKey key(String secret) {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    static String sign(SecretKey key, String subject, Map<String, Object> claims, Duration ttl) {
        Instant now = Instant.now();
        return Jwts.builder()
                .claims(claims)
                .subject(subject)
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(ttl)))
                .signWith(key)
                .compact();
    }

    static Optional<Claims> verify(SecretKey key, String token) {
        try {
            return Optional.of(Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload());
        } catch (JwtException | IllegalArgumentException e) {
            return Optional.empty();
        }
    }

    public static final class AccessToken {
        public static final String USER_ID_CLAIM = "userId";
        public static final String ROLE_CLAIM = "role";

        private final SecretKey key;

        public AccessToken(String secret) {
            this.key = key(secret);
        }

        public String generateToken(String username, String userId, @Nullable String role, Duration ttl) {
            Map<String, Object> claims = new HashMap<>();
            claims.put(USER_ID_CLAIM, userId);
            if (role != null) {
                claims.put(ROLE_CLAIM, role);
            }
            return sign(key, username, claims, ttl);
        }

        /** Claims of a valid, unexpired access token. */
        public Optional<Claims> verify(String token) {
            return JwtTokenUtil.verify(key, token);
        }
    }

    public static final class RefreshToken {
        private final SecretKey key;

        public RefreshToken(String secret) {
            this.key = key(secret);
        }

        public String generateToken(String username, Duration ttl) {
            return sign(key, username, Map.of(), ttl);
        }

        /** Username of a valid, unexpired refresh token. */
        public Optional<String> verifyUsername(String token) {
            return JwtTokenUtil.verify(key, token).map(Claims::getSubject);
        }
    }

    public static final class ForgotPasswordToken {
        private static final Duration TTL = Duration.ofMinutes(5);

        private final SecretKey key;

        public ForgotPasswordToken(String secret) {
            this.key = key(secret);
        }

        public String generateToken(String username) {
            return sign(key, username, Map.of(), TTL);
        }

        /** Username of a valid forgot-password token that has not expired (five minutes). */
        public Optional<String> verifyUsername(String token) {
            return JwtTokenUtil.verify(key, token).map(Claims::getSubject);
        }
    }
}
