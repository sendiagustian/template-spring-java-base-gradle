package com.sendistudio.base.app.dialects;

import java.sql.Types;
import java.util.Set;

import org.hibernate.community.dialect.SQLiteDialect;

/**
 * SQLite has a single 64-bit integer storage class, and an auto-increment key must be declared
 * {@code INTEGER PRIMARY KEY}. Schema validation would reject that column for a {@code Long} id (BIGINT), so integral
 * types are treated as equivalent. Selected through {@code DatabaseEngine.SQLITE}; loaded only on that engine.
 */
public class SqliteDialect extends SQLiteDialect {

    private static final Set<Integer> INTEGRAL_TYPES = Set.of(Types.TINYINT, Types.SMALLINT, Types.INTEGER,
            Types.BIGINT);

    @Override
    public boolean equivalentTypes(int typeCode1, int typeCode2) {
        return super.equivalentTypes(typeCode1, typeCode2)
                || (INTEGRAL_TYPES.contains(typeCode1) && INTEGRAL_TYPES.contains(typeCode2));
    }
}
