package com.jcaa.usersmanagement.infrastructure.adapter.persistence.config;

public record DatabaseConfig(
    DatabaseEngine engine,
    String host,
    int port,
    String databaseName,
    String username,
    String password) {

  /** Mantiene la configuracion anterior: sin motor explicito se usa SQL Server. */
  public DatabaseConfig(
      final String host,
      final int port,
      final String databaseName,
      final String username,
      final String password) {
    this(DatabaseEngine.SQLSERVER, host, port, databaseName, username, password);
  }

  public String buildJdbcUrl() {
    return engine.buildJdbcUrl(host, port, databaseName);
  }
}
