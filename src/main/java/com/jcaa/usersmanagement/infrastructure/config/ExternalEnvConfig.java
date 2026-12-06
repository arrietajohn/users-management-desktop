package com.jcaa.usersmanagement.infrastructure.config;

import com.jcaa.usersmanagement.infrastructure.adapter.email.SmtpConfig;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.config.RemoteDatabaseConfig;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * Lee las credenciales y parámetros externos del CEA. Orden de búsqueda: variable de entorno y,
 * si no existe, el archivo {@code .env} (o el indicado en {@code APP_ENV_FILE}). El archivo
 * {@code .env} está en {@code .gitignore}: las credenciales nunca se suben al repositorio.
 */
public final class ExternalEnvConfig {

  private static final String ENV_FILE_VARIABLE = "APP_ENV_FILE";
  private static final String DEFAULT_ENV_FILE = ".env";

  private final Map<String, String> fileValues;
  private final Function<String, String> environment;

  ExternalEnvConfig(final Map<String, String> fileValues, final Function<String, String> environment) {
    this.fileValues = Map.copyOf(fileValues);
    this.environment = environment;
  }

  public static ExternalEnvConfig load() {
    final String customFile = System.getenv(ENV_FILE_VARIABLE);
    final Path envFile = Path.of(customFile == null || customFile.isBlank() ? DEFAULT_ENV_FILE : customFile);
    return new ExternalEnvConfig(readEnvFile(envFile), System::getenv);
  }

  // ── valores genéricos ───────────────────────────────────────────────────────────────────────

  public String required(final String key) {
    final String value = lookup(key);
    if (value == null) {
      throw ConfigurationException.becauseMissingVariable(key);
    }
    return value;
  }

  public String optional(final String key, final String defaultValue) {
    final String value = lookup(key);
    return value == null ? defaultValue : value;
  }

  public int optionalInt(final String key, final int defaultValue) {
    final String value = lookup(key);
    return value == null ? defaultValue : parseInt(key, value);
  }

  public int requiredInt(final String key) {
    return parseInt(key, required(key));
  }

  // ── configuraciones compuestas ──────────────────────────────────────────────────────────────

  public RemoteDatabaseConfig databaseConfig() {
    return new RemoteDatabaseConfig(
        required("DB_HOST"),
        requiredInt("DB_PORT"),
        required("DB_NAME"),
        required("DB_USER"),
        required("DB_PASSWORD"),
        optional("DB_SSL_MODE", "REQUIRED"));
  }

  public SmtpConfig smtpConfig() {
    return new SmtpConfig(
        optional("SMTP_HOST", "smtp-relay.brevo.com"),
        optionalInt("SMTP_PORT", 587),
        required("SMTP_USERNAME"),
        required("SMTP_PASSWORD"),
        required("SMTP_FROM_ADDRESS"),
        optional("SMTP_FROM_NAME", "CEA Album Musical"));
  }

  public Path reportsDirectory() {
    return Path.of(optional("REPORTS_DIR", "reports"));
  }

  /** Correo de prueba sugerido para las notificaciones; vacío si no se configuró. */
  public String notificationRecipient() {
    return optional("REPORT_NOTIFICATION_TO", "");
  }

  // ── internos ────────────────────────────────────────────────────────────────────────────────

  private String lookup(final String key) {
    final String fromEnv = environment.apply(key);
    if (fromEnv != null && !fromEnv.isBlank()) {
      return fromEnv.trim();
    }
    final String fromFile = fileValues.get(key);
    return fromFile == null || fromFile.isBlank() ? null : fromFile.trim();
  }

  private static int parseInt(final String key, final String value) {
    try {
      return Integer.parseInt(value.trim());
    } catch (final NumberFormatException exception) {
      throw ConfigurationException.becauseInvalidVariable(key);
    }
  }

  static Map<String, String> readEnvFile(final Path envFile) {
    final Map<String, String> values = new HashMap<>();
    if (!Files.isRegularFile(envFile)) {
      return values;
    }
    try {
      for (final String rawLine : Files.readAllLines(envFile, StandardCharsets.UTF_8)) {
        parseLine(rawLine, values);
      }
    } catch (final IOException exception) {
      throw ConfigurationException.becauseLoadFailed(exception);
    }
    return values;
  }

  private static void parseLine(final String rawLine, final Map<String, String> values) {
    String line = rawLine.trim();
    if (line.isEmpty() || line.startsWith("#")) {
      return;
    }
    if (line.startsWith("export ")) {
      line = line.substring("export ".length()).trim();
    }
    final int separator = line.indexOf('=');
    if (separator <= 0) {
      return;
    }
    final String key = line.substring(0, separator).trim();
    values.put(key, stripQuotes(line.substring(separator + 1).trim()));
  }

  private static String stripQuotes(final String value) {
    if (value.length() >= 2) {
      final char first = value.charAt(0);
      final char last = value.charAt(value.length() - 1);
      if ((first == '"' && last == '"') || (first == '\'' && last == '\'')) {
        return value.substring(1, value.length() - 1);
      }
    }
    return value;
  }
}
