
package com.jcaa.usersmanagement.infrastructure.adapter.persistence.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class PostgreSQLConnectionFactory {

    private PostgreSQLConnectionFactory() {
    }

    public static Connection createConnection(PostgreSQLConfig config)
            throws SQLException {

        return DriverManager.getConnection(
                config.buildJdbcUrl(),
                config.username(),
                config.password()
        );
    }
}
