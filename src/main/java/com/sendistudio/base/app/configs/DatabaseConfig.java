package com.sendistudio.base.app.configs;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import javax.sql.DataSource;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.sendistudio.base.app.helpers.ProfileHelper;
import com.sendistudio.base.app.properties.DatabaseEngine;
import com.sendistudio.base.app.properties.DatabaseProperties;
import com.sendistudio.base.app.properties.DatabaseProperties.Env;
import com.zaxxer.hikari.HikariDataSource;

import lombok.RequiredArgsConstructor;

/*
 * One engine for every profile (`database.engine`); the URL and credentials come from the active profile's
 * block in properties/database.yaml. JPA and Flyway both use this DataSource. The matching driver must be
 * bundled at build time (build.gradle.kts reads database.yaml, or -PdbEngines=...).
 */
@Configuration
@RequiredArgsConstructor
public class DatabaseConfig {

    private final ProfileHelper profile;

    private final DatabaseProperties databaseProperties;

    @Bean
    DatabaseEngine databaseEngine() {
        DatabaseEngine engine = databaseProperties.getEngine();
        if (engine == null) {
            throw new IllegalStateException(
                    "Missing 'database.engine': copy properties/sample.database.yaml to database.yaml "
                            + "or set DATABASE_ENGINE to one of: sqlite, postgresql, mysql, oracle");
        }
        return engine;
    }

    @Bean
    DataSource dataSource(DatabaseEngine engine) {
        Env config = profile.pick(databaseProperties.getLocal(), databaseProperties.getStaging(),
                databaseProperties.getProd());

        try {
            Class.forName(engine.getDriverClass());
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException(
                    "JDBC driver for " + engine + " is not on the classpath. "
                            + "Rebuild with -PdbEngines=" + engine.name().toLowerCase(),
                    e);
        }

        if (engine == DatabaseEngine.SQLITE) {
            ensureSqliteDirectoryExists(config.getUrl());
        }

        HikariDataSource dataSource = new HikariDataSource();
        dataSource.setDriverClassName(engine.getDriverClass());
        dataSource.setJdbcUrl(config.getUrl());

        String username = config.getUsername();
        if (username != null && !username.isBlank()) {
            dataSource.setUsername(username);
        }
        String password = config.getPassword();
        if (password != null && !password.isBlank()) {
            dataSource.setPassword(password);
        }

        dataSource.setMaximumPoolSize(engine.getMaxPoolSize());
        dataSource.setMinimumIdle(engine.getMinIdle());

        // virtual threads wait cheaply for a connection; a burst queues here instead of failing fast
        dataSource.setConnectionTimeout(30_000);
        dataSource.setIdleTimeout(300_000);
        dataSource.setMaxLifetime(1_800_000);
        dataSource.setPoolName("AppConnectionPool");

        return dataSource;
    }

    // The SQLite driver creates the db file but not its parent directories
    private void ensureSqliteDirectoryExists(String jdbcUrl) {
        String path = jdbcUrl.replaceFirst("^jdbc:sqlite:", "");
        if (path.isBlank() || path.startsWith(":memory:") || path.startsWith("file::memory:")) {
            return;
        }

        Path parent = Path.of(path).toAbsolutePath().getParent();
        if (parent == null) {
            return;
        }

        try {
            Files.createDirectories(parent);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to create SQLite data directory: " + parent, e);
        }
    }
}
