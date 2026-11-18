package com.sendistudio.base.app.utils;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;

import org.junit.jupiter.api.Test;

class JwtTokenUtilTest {

    private static final String ACCESS_SECRET = "access-secret-0123456789abcdef-0123";
    private static final String REFRESH_SECRET = "refresh-secret-0123456789abcdef-012";

    private final JwtTokenUtil.AccessToken accessToken = new JwtTokenUtil.AccessToken(ACCESS_SECRET);

    @Test
    void validTokenCarriesItsClaims() {
        String token = accessToken.generateToken("alice", "user-1", "Admin", Duration.ofMinutes(5));

        assertThat(accessToken.verify(token)).hasValueSatisfying(claims -> {
            assertThat(claims.getSubject()).isEqualTo("alice");
            assertThat(claims.get(JwtTokenUtil.AccessToken.USER_ID_CLAIM, String.class)).isEqualTo("user-1");
        });
    }

    @Test
    void expiredTokenIsRejected() {
        String token = accessToken.generateToken("alice", "user-1", null, Duration.ofSeconds(-1));

        assertThat(accessToken.verify(token)).isEmpty();
    }

    @Test
    void tokenOfAnotherTypeIsRejected() {
        String refresh = new JwtTokenUtil.RefreshToken(REFRESH_SECRET).generateToken("alice", Duration.ofMinutes(5));

        assertThat(accessToken.verify(refresh)).isEmpty();
    }

    @Test
    void malformedTokenIsRejected() {
        assertThat(accessToken.verify("not-a-jwt")).isEmpty();
    }
}
