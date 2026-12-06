package com.jcaa.usersmanagement.infrastructure.config;

public final class ConfigurationException extends RuntimeException {

  private static final String MESSAGE_LOAD = "Failed to load the application configuration.";
  private static final String MESSAGE_MISSING =
      "Falta la variable de configuración '%s'. Defínela como variable de entorno o en el archivo .env.";
  private static final String MESSAGE_INVALID =
      "La variable de configuración '%s' tiene un valor inválido.";

  private ConfigurationException(final String message, final Throwable cause) {
    super(message, cause);
  }

  public static ConfigurationException becauseLoadFailed(final Throwable cause) {
    return new ConfigurationException(MESSAGE_LOAD, cause);
  }

  public static ConfigurationException becauseMissingVariable(final String name) {
    return new ConfigurationException(String.format(MESSAGE_MISSING, name), null);
  }

  public static ConfigurationException becauseInvalidVariable(final String name) {
    return new ConfigurationException(String.format(MESSAGE_INVALID, name), null);
  }
}
