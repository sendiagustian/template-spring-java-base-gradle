package com.sendistudio.base.domain.system.repositories;

import java.sql.Connection;
import java.sql.SQLException;

import javax.sql.DataSource;

import org.springframework.stereotype.Repository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/*
 * Not a Spring Data repository: there is no table to map. It only checks that a pooled connection is alive.
 */
@Slf4j
@Repository
@RequiredArgsConstructor
public class HealthCheckRepository {

    private static final int VALIDATION_TIMEOUT_SECONDS = 2;

    private final DataSource dataSource;

    public boolean isConnectionValid() {
        try (Connection connection = dataSource.getConnection()) {
            return connection.isValid(VALIDATION_TIMEOUT_SECONDS);
        } catch (SQLException e) {
            log.error("Database connection check failed: {}", e.getMessage());
            return false;
        }
    }
}
