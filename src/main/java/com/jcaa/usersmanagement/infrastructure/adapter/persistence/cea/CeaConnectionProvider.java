
package com.jcaa.usersmanagement.infrastructure.adapter.persistence.cea;

import com.jcaa.usersmanagement.infrastructure.adapter.persistence.config.PostgreSQLConfig;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.config.PostgreSQLConnectionFactory;

import java.sql.Connection;
import java.sql.SQLException;

public final class CeaConnectionProvider {

    private final PostgreSQLConfig config;

    public CeaConnectionProvider(PostgreSQLConfig config) {
        this.config = config;
    }

    public Connection openConnection() throws SQLException {
        return PostgreSQLConnectionFactory.createConnection(config);
    }
}
