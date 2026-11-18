package com.sendistudio.base.app.properties;

import org.jspecify.annotations.Nullable;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Supported database engines. Bound from `engine:` in properties/database.yaml
 * (case-insensitive). Adding a new engine: one constant here, one entry in
 * `engineArtifacts` in build.gradle.kts, and one folder in db/migration.
 */
@Getter
@RequiredArgsConstructor
public enum DatabaseEngine {
    // SQLite supports only 1 concurrent writer; its dialect builds on hibernate-community-dialects
    SQLITE("org.sqlite.JDBC", "com.sendistudio.base.app.dialects.SqliteDialect", 1, 1),
    POSTGRESQL("org.postgresql.Driver", null, 10, 2),
    MYSQL("com.mysql.cj.jdbc.Driver", null, 10, 2),
    ORACLE("oracle.jdbc.OracleDriver", null, 10, 2);

    private final String driverClass;

    /** Hibernate dialect to force, or null to let Hibernate detect it from the connection. */
    private final @Nullable String dialectClass;

    private final int maxPoolSize;
    private final int minIdle;
}
