package com.jcaa.usersmanagement.infrastructure.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Properties;

/**
 * Carga la configuracion de la aplicacion.
 *
 * <p>Orden de prioridad (el ultimo gana):
 *
 * <ol>
 *   <li>{@code application.properties} del classpath (solo valores de ejemplo, va en el repo).
 *   <li>Archivo externo {@code config.local.properties} en la carpeta donde se ejecuta la app
 *       (esta en .gitignore, ahi van las credenciales reales). Se puede cambiar la ruta con
 *       {@code -Dapp.config=ruta}.
 *   <li>Variables de entorno con prefijo {@code APP_}: {@code db.host} se lee de {@code
 *       APP_DB_HOST}, {@code smtp.password} de {@code APP_SMTP_PASSWORD}, etc.
 * </ol>
 *
 * <p>Con {@code -Dapp.config=none} se desactivan el archivo externo y las variables de entorno
 * (lo usan las pruebas para no depender de la maquina).
 */
public final class AppProperties {

  private static final String PROPERTIES_FILE = "application.properties";
  static final String EXTERNAL_FILE_PROPERTY = "app.config";
  static final String DEFAULT_EXTERNAL_FILE = "config.local.properties";
  static final String DISABLED = "none";
  private static final String ENV_PREFIX = "APP_";

  private final Properties properties;

  public AppProperties() {
    this(AppProperties.class.getClassLoader().getResourceAsStream(PROPERTIES_FILE));
    applyOverrides(
        System.getProperty(EXTERNAL_FILE_PROPERTY, DEFAULT_EXTERNAL_FILE), System.getenv());
  }

  // Package-private — test entry point: inject null to simulate file-not-found,
  // a failing stream to simulate IOException, or a valid stream for the happy path.
  AppProperties(final InputStream stream) {
    this.properties = doLoad(stream);
  }

  private static Properties doLoad(final InputStream stream) {
    Objects.requireNonNull(stream, "File not found in classpath: " + PROPERTIES_FILE);
    final Properties props = new Properties();
    try (stream) {
      props.load(stream);
    } catch (final IOException exception) {
      throw ConfigurationException.becauseLoadFailed(exception);
    }
    return props;
  }

  // Package-private para poder probar las sobrescrituras sin tocar el entorno real.
  void applyOverrides(final String externalFile, final Map<String, String> environment) {
    if (DISABLED.equalsIgnoreCase(externalFile)) {
      return;
    }
    loadExternalFile(Path.of(externalFile));
    for (final String key : properties.stringPropertyNames()) {
      final String value = environment.get(toEnvName(key));
      if (value != null && !value.isBlank()) {
        properties.setProperty(key, value);
      }
    }
  }

  private void loadExternalFile(final Path file) {
    if (!Files.isRegularFile(file)) {
      return;
    }
    try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
      final Properties external = new Properties();
      external.load(reader);
      properties.putAll(external);
    } catch (final IOException exception) {
      throw ConfigurationException.becauseLoadFailed(exception);
    }
  }

  static String toEnvName(final String key) {
    return ENV_PREFIX + key.replace('.', '_').toUpperCase(Locale.ROOT);
  }

  public String get(final String key) {
    final String value = properties.getProperty(key);
    Objects.requireNonNull(value, "Property not found in " + PROPERTIES_FILE + ": " + key);
    return value;
  }

  public String getOrDefault(final String key, final String defaultValue) {
    return properties.getProperty(key, defaultValue);
  }

  public int getInt(final String key) {
    return Integer.parseInt(get(key));
  }
}
