package com.jcaa.usersmanagement.infrastructure.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Properties;

/**
 * Configuracion de la aplicacion. Cada clave se resuelve en este orden:
 *
 * <ol>
 *   <li>Variable de entorno con el nombre de la clave en mayusculas y con guion bajo en lugar de
 *       punto (por ejemplo {@code db.password} se lee de {@code DB_PASSWORD}).
 *   <li>Archivo {@code application-local.properties} en la carpeta desde donde se ejecuta la
 *       aplicacion. Git lo ignora, por eso ahi van las credenciales reales.
 *   <li>{@code application.properties} del classpath, que solo trae valores de ejemplo.
 * </ol>
 */
public final class AppProperties {

  private static final String PROPERTIES_FILE = "application.properties";
  static final String LOCAL_PROPERTIES_FILE = "application-local.properties";

  private final Properties properties;
  private final Properties localProperties;
  private final Map<String, String> environment;

  public AppProperties() {
    this(
        AppProperties.class.getClassLoader().getResourceAsStream(PROPERTIES_FILE),
        loadLocalFile(Path.of(LOCAL_PROPERTIES_FILE)),
        System.getenv());
  }

  // Package-private — test entry point: inject null to simulate file-not-found,
  // a failing stream to simulate IOException, or a valid stream for the happy path.
  AppProperties(final InputStream stream) {
    this(stream, new Properties(), Map.of());
  }

  // Package-private — test entry point to inject the local file and the environment.
  AppProperties(
      final InputStream stream,
      final Properties localProperties,
      final Map<String, String> environment) {
    this.properties = doLoad(stream);
    this.localProperties = localProperties;
    this.environment = environment;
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

  /** Carga el archivo local de credenciales; si no existe retorna una configuracion vacia. */
  static Properties loadLocalFile(final Path path) {
    final Properties props = new Properties();
    if (!Files.isRegularFile(path)) {
      return props;
    }
    try (InputStream stream = Files.newInputStream(path)) {
      props.load(stream);
    } catch (final IOException exception) {
      throw ConfigurationException.becauseLoadFailed(exception);
    }
    return props;
  }

  static String toEnvironmentKey(final String key) {
    return key.toUpperCase(Locale.ROOT).replace('.', '_');
  }

  public String get(final String key) {
    final String environmentValue = environment.get(toEnvironmentKey(key));
    if (environmentValue != null && !environmentValue.isBlank()) {
      return environmentValue;
    }
    final String localValue = localProperties.getProperty(key);
    if (localValue != null) {
      return localValue;
    }
    final String value = properties.getProperty(key);
    Objects.requireNonNull(value, "Property not found in " + PROPERTIES_FILE + ": " + key);
    return value;
  }

  public int getInt(final String key) {
    return Integer.parseInt(get(key));
  }
}
