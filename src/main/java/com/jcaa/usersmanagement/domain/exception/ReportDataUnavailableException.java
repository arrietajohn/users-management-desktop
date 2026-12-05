package com.jcaa.usersmanagement.domain.exception;

/** La base de datos (remota) no respondio o fallo al ejecutar una consulta del CEA. */
public final class ReportDataUnavailableException extends DomainException {

  private static final String MESSAGE =
      "No se pudo consultar la base de datos remota para la consulta '%s'. Detalle: %s";

  private ReportDataUnavailableException(final String message, final Throwable cause) {
    super(message, cause);
  }

  public static ReportDataUnavailableException becauseQueryFailed(
      final String queryName, final Throwable cause) {
    return new ReportDataUnavailableException(
        String.format(MESSAGE, queryName, cause.getMessage()), cause);
  }
}
