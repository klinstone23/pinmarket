package com.pinmarket.service;

import java.sql.PreparedStatement;
import org.springframework.jdbc.core.ConnectionCallback;
import org.springframework.jdbc.core.JdbcTemplate;

public final class JdbcInsertIgnore {
    private JdbcInsertIgnore() {}

    public static int execute(
        JdbcTemplate jdbc,
        String mysqlSql,
        String postgresqlSql,
        Object... args
    ) {
        return jdbc.execute((ConnectionCallback<Integer>) connection -> {
            String database = connection.getMetaData().getDatabaseProductName();
            String sql;

            if ("PostgreSQL".equalsIgnoreCase(database)) {
                sql = postgresqlSql;
            } else if ("MySQL".equalsIgnoreCase(database)
                    || "MariaDB".equalsIgnoreCase(database)) {
                sql = mysqlSql;
            } else {
                throw new IllegalStateException(
                    "Unsupported database for duplicate-safe insert: " + database
                );
            }

            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                for (int i = 0; i < args.length; i++) {
                    statement.setObject(i + 1, args[i]);
                }
                return statement.executeUpdate();
            }
        });
    }
}
