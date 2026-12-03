package com.jcaa.usersmanagement.infrastructure.config;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Properties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Tests for AppProperties.
 *
 * <p>Covers: constructor happy path, {@code doLoad()} exceptional branches (null stream and failing
 * stream), {@code get()} (existing key and missing key), and {@code getInt()} (valid numeric value
 * and non-numeric value).
 */
@DisplayName("AppProperties")
class AppPropertiesTest {

  private static final String KEY_STRING = "db.host";
  private static final String KEY_INT = "db.port";
  private static final String KEY_MISSING = "nonexistent.key";

  private static final String EXPECTED_STRING = "localhost";
  private static final int EXPECTED_INT = 3306;

  private AppProperties appProperties;

  @BeforeEach
  void setUp() {
    // Solo el application.properties de pruebas: sin variables de entorno ni archivo local,
    // para que el resultado no dependa de la maquina donde se ejecuta.
    appProperties = new AppProperties(classpathStream());
  }

  private static InputStream classpathStream() {
    return AppPropertiesTest.class.getClassLoader().getResourceAsStream("application.properties");
  }

  // ── constructor — happy path

  @Test
  @DisplayName("constructor loads application.properties without throwing")
  void shouldLoadPropertiesFileWithoutThrowing() {
    assertNotNull(
        new AppProperties(), "constructor must not throw when the file exists in the classpath");
  }

  // ── orden de resolucion: variable de entorno > archivo local > application.properties

  @Test
  @DisplayName("get() prefers the environment variable over the local file and the classpath")
  void shouldPreferEnvironmentVariable() {
    final Properties local = new Properties();
    local.setProperty("db.password", "local-secret");

    final AppProperties loaded =
        new AppProperties(classpathStream(), local, Map.of("DB_PASSWORD", "env-secret"));

    assertEquals("env-secret", loaded.get("db.password"));
  }

  @Test
  @DisplayName("get() uses the local file when there is no environment variable")
  void shouldUseLocalFileWhenNoEnvironmentVariable() {
    final Properties local = new Properties();
    local.setProperty("db.host", "remote.example.com");

    final AppProperties loaded = new AppProperties(classpathStream(), local, Map.of());

    assertEquals("remote.example.com", loaded.get("db.host"));
  }

  @Test
  @DisplayName("get() ignores blank environment variables")
  void shouldIgnoreBlankEnvironmentVariable() {
    final AppProperties loaded =
        new AppProperties(classpathStream(), new Properties(), Map.of("DB_HOST", "  "));

    assertEquals(EXPECTED_STRING, loaded.get(KEY_STRING));
  }

  @Test
  @DisplayName("toEnvironmentKey() converts dots to underscores in upper case")
  void shouldConvertKeyToEnvironmentName() {
    assertEquals("SMTP_FROM_ADDRESS", AppProperties.toEnvironmentKey("smtp.from.address"));
  }

  @Test
  @DisplayName("loadLocalFile() returns empty properties when the file does not exist")
  void shouldReturnEmptyWhenLocalFileIsMissing(@TempDir final Path tempDir) {
    assertTrue(AppProperties.loadLocalFile(tempDir.resolve("missing.properties")).isEmpty());
  }

  @Test
  @DisplayName("loadLocalFile() loads the values of an existing file")
  void shouldLoadExistingLocalFile(@TempDir final Path tempDir) throws IOException {
    final Path file = tempDir.resolve("application-local.properties");
    Files.writeString(file, "db.username=local_user\n");

    assertEquals("local_user", AppProperties.loadLocalFile(file).getProperty("db.username"));
  }

  // ── doLoad() — null stream (file not found)

  @Test
  @DisplayName("constructor(InputStream) loads properties from a valid stream")
  void shouldLoadPropertiesFromValidStream() throws IOException {
    // Arrange
    final String content = "custom.key=custom.value\n";

    // Act + Assert
    try (final InputStream stream =
        new ByteArrayInputStream(content.getBytes(StandardCharsets.UTF_8))) {
      final AppProperties loaded = new AppProperties(stream);
      assertEquals(
          "custom.value",
          loaded.get("custom.key"),
          "must load the property value from the injected stream");
    }
  }

  @Test
  @DisplayName(
      "constructor(InputStream) throws NullPointerException when stream is null (file not found)")
  void shouldThrowNullPointerExceptionWhenStreamIsNull() {
    // Arrange
    // Act + Assert
    assertThrows(
        NullPointerException.class,
        () -> new AppProperties(null),
        "must throw NullPointerException when the InputStream is null");
  }

  // ── doLoad() — IOException on read

  @Test
  @DisplayName("constructor throws ConfigurationException when the stream fails on read")
  void shouldThrowConfigurationExceptionOnIOException() throws IOException {
    // Arrange — InputStream that throws IOException on every read attempt
    try (final InputStream failingStream =
        new InputStream() {
          @Override
          public int read() throws IOException {
            throw new IOException("Simulated read failure");
          }

          @Override
          public int read(final byte[] buffer, final int offset, final int length)
              throws IOException {
            throw new IOException("Simulated read failure");
          }
        }) {

      // Act + Assert
      assertThrows(
          ConfigurationException.class,
          () -> new AppProperties(failingStream),
          "must throw ConfigurationException when the InputStream throws IOException on read");
    }
  }

  // ── get()

  @Test
  @DisplayName("get() returns the correct value for an existing key")
  void shouldReturnCorrectValueForExistingKey() {
    // Act
    final String result = appProperties.get(KEY_STRING);

    // Assert
    assertEquals(
        EXPECTED_STRING,
        result,
        "value must match the one defined in the test application.properties");
  }

  @Test
  @DisplayName("get() throws NullPointerException when the key does not exist")
  void shouldThrowNullPointerExceptionForMissingKey() {
    // Act + Assert
    final NullPointerException exception =
        assertThrows(NullPointerException.class, () -> appProperties.get(KEY_MISSING));

    assertTrue(
        exception.getMessage().contains(KEY_MISSING),
        "error message must include the searched key to ease diagnosis");
  }

  // ── getInt()

  @Test
  @DisplayName("getInt() returns the correct integer for a numeric key")
  void shouldReturnParsedIntForNumericKey() {
    // Act
    final int result = appProperties.getInt(KEY_INT);

    // Assert
    assertEquals(
        EXPECTED_INT,
        result,
        "integer value must match the one defined in the test application.properties");
  }

  @Test
  @DisplayName("getInt() throws NumberFormatException when the value is not a valid integer")
  void shouldThrowNumberFormatExceptionForNonIntegerValue() {
    // Act + Assert
    assertThrows(
        NumberFormatException.class,
        () -> appProperties.getInt(KEY_STRING),
        "must throw NumberFormatException when the key value is a non-numeric string");
  }
}
