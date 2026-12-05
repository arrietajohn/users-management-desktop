package com.jcaa.usersmanagement.infrastructure.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.jcaa.usersmanagement.infrastructure.adapter.persistence.config.DatabaseConfig;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

@DisplayName("AppProperties - archivo externo y variables de entorno")
class AppPropertiesOverridesTest {

  private static AppProperties base() {
    final String content = "db.host=localhost\ndb.password=ejemplo\nsmtp.password=ejemplo\n";
    return new AppProperties(new ByteArrayInputStream(content.getBytes(StandardCharsets.UTF_8)));
  }

  @Test
  @DisplayName("el archivo externo reemplaza los valores del classpath")
  void externalFileOverridesClasspathValues(@TempDir final Path dir) throws Exception {
    final Path file = dir.resolve("config.local.properties");
    Files.writeString(file, "db.host=remoto.ejemplo.com\ndb.password=secreta\n");
    final AppProperties props = base();

    props.applyOverrides(file.toString(), Map.of());

    assertEquals("remoto.ejemplo.com", props.get("db.host"));
    assertEquals("secreta", props.get("db.password"));
  }

  @Test
  @DisplayName("las variables de entorno APP_ tienen la ultima palabra")
  void environmentVariablesWin(@TempDir final Path dir) throws Exception {
    final Path file = dir.resolve("config.local.properties");
    Files.writeString(file, "smtp.password=del-archivo\n");
    final AppProperties props = base();

    props.applyOverrides(file.toString(), Map.of("APP_SMTP_PASSWORD", "del-entorno"));

    assertEquals("del-entorno", props.get("smtp.password"));
  }

  @Test
  @DisplayName("con app.config=none no se aplica ninguna sobrescritura")
  void disabledKeepsClasspathValues() {
    final AppProperties props = base();

    props.applyOverrides("none", Map.of("APP_DB_HOST", "no-debe-usarse"));

    assertEquals("localhost", props.get("db.host"));
  }

  @Test
  @DisplayName("si el archivo externo no existe se usan los valores del classpath")
  void missingExternalFileIsIgnored(@TempDir final Path dir) {
    final AppProperties props = base();

    props.applyOverrides(dir.resolve("no-existe.properties").toString(), Map.of());

    assertEquals("localhost", props.get("db.host"));
    assertEquals("valor", props.getOrDefault("clave.inexistente", "valor"));
  }

  @Test
  @DisplayName("toEnvName convierte la clave al nombre de la variable")
  void toEnvNameConvertsKey() {
    assertEquals("APP_DB_SSL_MODE", AppProperties.toEnvName("db.ssl.mode"));
  }

  @Test
  @DisplayName("DatabaseConfig usa sslMode cuando la base es remota")
  void databaseConfigBuildsSslUrl() {
    final DatabaseConfig local = new DatabaseConfig("localhost", 3306, "bd", "u", "p");
    final DatabaseConfig remota = new DatabaseConfig("h.cloud", 1234, "bd", "u", "p", "required");

    assertEquals(
        "jdbc:mysql://localhost:3306/bd?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true",
        local.buildJdbcUrl());
    assertEquals("jdbc:mysql://h.cloud:1234/bd?sslMode=REQUIRED&serverTimezone=UTC", remota.buildJdbcUrl());
  }
}
