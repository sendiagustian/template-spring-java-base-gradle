package com.sendistudio.base;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.UUID;

import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import com.sendistudio.base.app.interceptors.RateLimitInterceptor;
import com.sendistudio.base.app.utils.JwtTokenUtil;

import jakarta.persistence.EntityManagerFactory;
import jakarta.servlet.http.Cookie;

/**
 * Full-stack test against a throwaway SQLite file: Flyway runs the sqlite migrations and Hibernate validates every
 * entity against them, so a wrong mapping fails here. Needs no Docker. Engine-specific migrations (postgresql, mysql,
 * oracle) are not exercised; add a Testcontainers base for the engine a project picks.
 */
@SpringBootTest(classes = MainApplication.class)
@AutoConfigureMockMvc
@ActiveProfiles("local")
@TestPropertySource(properties = {
        "database.engine=sqlite",
        "application.security.jwt.access-secret=test-access-secret-0123456789abcdef",
        "application.security.jwt.refresh-secret=test-refresh-secret-0123456789abcdef",
        "application.security.jwt.forgot-password-secret=test-forgot-secret-0123456789abcdef",
        "jasypt.encryptor.password=test-encryptor-password",
        "application.timezone=Asia/Jakarta",
        "application.security.cors.allowed-origins=http://localhost:3000",
        "spring.jpa.properties.hibernate.generate_statistics=true",
        "logging.level.org.hibernate.engine.internal.StatisticalLoggingSessionEventListener=WARN"
})
public abstract class IntegrationTestBase {

    protected static final String ALLOWED_ORIGIN = "http://localhost:3000";

    private static final Path DATABASE = createDatabaseFile();

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    private JwtTokenUtil.AccessToken accessToken;

    @Autowired
    private EntityManagerFactory entityManagerFactory;

    @Autowired
    private RateLimitInterceptor rateLimitInterceptor;

    private static Path createDatabaseFile() {
        try {
            Path directory = Files.createTempDirectory("base-test-db");
            directory.toFile().deleteOnExit();
            return directory.resolve("test.db");
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        registry.add("database.local.url", () -> "jdbc:sqlite:" + DATABASE.toAbsolutePath());
    }

    @BeforeEach
    void resetRateLimits() {
        rateLimitInterceptor.clear();
    }

    /** Authorization header value for a user with the given id. */
    protected String bearer(String userId) {
        return "Bearer " + accessToken.generateToken(userId + "@test.local", userId, "User", Duration.ofHours(1));
    }

    /**
     * Sends a CSRF token the way a browser does: the XSRF-TOKEN cookie plus the same value in X-XSRF-TOKEN. Used
     * instead of spring-security-test's csrf(), which swaps the repository of the shared filter for later tests.
     */
    protected static RequestPostProcessor csrfToken() {
        String token = UUID.randomUUID().toString();
        return request -> {
            request.setCookies(new Cookie("XSRF-TOKEN", token));
            request.addHeader("X-XSRF-TOKEN", token);
            return request;
        };
    }

    /** Number of SQL statements the action prepares; use it to prove an endpoint has no N+1 queries. */
    protected long countStatements(ThrowingRunnable action) throws Exception {
        Statistics statistics = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
        statistics.clear();
        action.run();
        return statistics.getPrepareStatementCount();
    }

    @FunctionalInterface
    protected interface ThrowingRunnable {
        void run() throws Exception;
    }
}
