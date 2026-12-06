package com.jcaa.usersmanagement.infrastructure.adapter.persistence.config;

/**
 * Parámetros de conexión a la base relacional remota (Aiven for MySQL). Exige TLS por defecto y
 * define tiempos máximos para que una base que no responde no deje la consola colgada.
 */
public record RemoteDatabaseConfig(
    String host, int port, String databaseName, String username, String password, String sslMode) {

  private static final String URL_TEMPLATE =
      "jdbc:mysql://%s:%d/%s?sslMode=%s&serverTimezone=UTC&connectTimeout=10000&socketTimeout=30000";

  public String buildJdbcUrl() {
    return String.format(URL_TEMPLATE, host, port, databaseName, sslMode);
  }

  /** Nunca imprime la contraseña (evita filtrarla en logs o trazas). */
  @Override
  public String toString() {
    return "RemoteDatabaseConfig[host=" + host + ", port=" + port + ", databaseName="
        + databaseName + ", username=" + username + ", password=****, sslMode=" + sslMode + "]";
  }
}
