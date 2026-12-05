package com.jcaa.usersmanagement.infrastructure.adapter.persistence.report;

import com.jcaa.usersmanagement.infrastructure.adapter.persistence.config.DatabaseConfig;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import lombok.RequiredArgsConstructor;

/** Conexion JDBC con tiempo maximo de espera, para no dejar la consola colgada. */
@RequiredArgsConstructor
public final class DriverManagerConnectionProvider implements ConnectionProvider {

  private final DatabaseConfig config;
  private final int timeoutMillis;

  @Override
  public Connection open() throws SQLException {
    return DriverManager.getConnection(buildUrl(), config.username(), config.password());
  }

  String buildUrl() {
    return config.buildJdbcUrl()
        + "&connectTimeout=" + timeoutMillis
        + "&socketTimeout=" + (timeoutMillis * 3)
        + "&characterEncoding=UTF-8";
  }
}
