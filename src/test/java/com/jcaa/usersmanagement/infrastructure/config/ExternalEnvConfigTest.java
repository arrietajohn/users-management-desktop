package com.jcaa.usersmanagement.infrastructure.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.jcaa.usersmanagement.infrastructure.adapter.persistence.config.RemoteDatabaseConfig;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ExternalEnvConfigTest {

  @TempDir Path tempDir;

  private ExternalEnvConfig fromFile(final String content, final Map<String, String> env)
      throws IOException {
    final Path file = tempDir.resolve(".env");
    Files.writeString(file, content);
    return new ExternalEnvConfig(ExternalEnvConfig.readEnvFile(file), env::get);
  }

  @Test
  void shouldReadValuesFromEnvFileIgnoringCommentsAndQuotes() throws IOException {
    final ExternalEnvConfig config =
        fromFile(
            "# comentario\nDB_HOST=host.test\nDB_PORT=\"12345\"\nexport DB_NAME=midb\n"
                + "DB_USER=usr\nDB_PASSWORD='con espacios'\n",
            Map.of());

    final RemoteDatabaseConfig db = config.databaseConfig();
    assertEquals("host.test", db.host());
    assertEquals(12345, db.port());
    assertEquals("midb", db.databaseName());
    assertEquals("con espacios", db.password());
    assertEquals("REQUIRED", db.sslMode());
  }

  @Test
  void shouldPreferEnvironmentVariablesOverFile() throws IOException {
    final ExternalEnvConfig config = fromFile("DB_HOST=del-archivo\n", Map.of("DB_HOST", "del-entorno"));
    assertEquals("del-entorno", config.required("DB_HOST"));
  }

  @Test
  void shouldFailWithClearMessageWhenVariableIsMissing() {
    final ExternalEnvConfig config = new ExternalEnvConfig(Map.of(), key -> null);
    final ConfigurationException exception =
        assertThrows(ConfigurationException.class, config::databaseConfig);
    assertTrue(exception.getMessage().contains("DB_HOST"));
  }

  @Test
  void shouldFailWhenNumericVariableIsInvalid() {
    final ExternalEnvConfig config = new ExternalEnvConfig(Map.of("DB_PORT", "abc"), key -> null);
    assertThrows(ConfigurationException.class, () -> config.requiredInt("DB_PORT"));
  }

  @Test
  void shouldUseDefaultsWhenEnvFileDoesNotExist() {
    final ExternalEnvConfig config =
        new ExternalEnvConfig(ExternalEnvConfig.readEnvFile(tempDir.resolve("no-existe.env")), key -> null);
    assertEquals("reports", config.reportsDirectory().toString());
    assertEquals("", config.notificationRecipient());
  }

  @Test
  void shouldNotLeakPasswordInToString() {
    final RemoteDatabaseConfig db = new RemoteDatabaseConfig("h", 1, "d", "u", "secreta", "REQUIRED");
    assertFalse(db.toString().contains("secreta"));
  }

  @Test
  void shouldBuildJdbcUrlWithTlsAndTimeouts() {
    final String url = new RemoteDatabaseConfig("h", 3306, "d", "u", "p", "REQUIRED").buildJdbcUrl();
    assertTrue(url.startsWith("jdbc:mysql://h:3306/d?"));
    assertTrue(url.contains("sslMode=REQUIRED"));
    assertTrue(url.contains("connectTimeout="));
  }
}
