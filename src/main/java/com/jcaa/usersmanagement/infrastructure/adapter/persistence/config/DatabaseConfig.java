package com.jcaa.usersmanagement.infrastructure.adapter.persistence.config;

/**
 * Datos de conexion a MySQL.
 *
 * <p>{@code sslMode} DISABLED deja la URL original (base local). Para un servicio remoto (Aiven,
 * TiDB Cloud...) se usa REQUIRED o VERIFY_CA, porque esos servicios solo aceptan conexiones
 * cifradas.
 */
public record DatabaseConfig(
    String host, int port, String databaseName, String username, String password, String sslMode) {

  private static final String SSL_DISABLED = "DISABLED";
  private static final String URL_TEMPLATE =
      "jdbc:mysql://%s:%d/%s?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
  private static final String URL_TEMPLATE_SSL =
      "jdbc:mysql://%s:%d/%s?sslMode=%s&serverTimezone=UTC";

  public DatabaseConfig(
      final String host,
      final int port,
      final String databaseName,
      final String username,
      final String password) {
    this(host, port, databaseName, username, password, SSL_DISABLED);
  }

  public String buildJdbcUrl() {
    if (sslMode == null || sslMode.isBlank() || SSL_DISABLED.equalsIgnoreCase(sslMode)) {
      return String.format(URL_TEMPLATE, host, port, databaseName);
    }
    return String.format(URL_TEMPLATE_SSL, host, port, databaseName, sslMode.toUpperCase());
  }
}
