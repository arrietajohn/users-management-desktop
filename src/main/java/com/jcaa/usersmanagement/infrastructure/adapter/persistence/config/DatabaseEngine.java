package com.jcaa.usersmanagement.infrastructure.adapter.persistence.config;

import java.util.Locale;
import lombok.RequiredArgsConstructor;

/**
 * Motores relacionales soportados por la capa de persistencia. Se elige con la propiedad {@code
 * db.engine}: {@code postgresql} (PostgreSQL local o Supabase) o {@code sqlserver}.
 */
@RequiredArgsConstructor
public enum DatabaseEngine {
  SQLSERVER("jdbc:sqlserver://%s:%d;databaseName=%s;encrypt=true;trustServerCertificate=true"),
  POSTGRESQL("jdbc:postgresql://%s:%d/%s?sslmode=prefer");

  private final String urlTemplate;

  public String buildJdbcUrl(final String host, final int port, final String databaseName) {
    return String.format(urlTemplate, host, port, databaseName);
  }

  public static DatabaseEngine fromString(final String value) {
    if (value == null || value.isBlank()) {
      throw new IllegalArgumentException("db.engine must be 'postgresql' or 'sqlserver'");
    }
    try {
      return valueOf(value.trim().toUpperCase(Locale.ROOT));
    } catch (final IllegalArgumentException exception) {
      throw new IllegalArgumentException(
          "Unsupported db.engine '" + value + "'. Use 'postgresql' or 'sqlserver'", exception);
    }
  }
}
