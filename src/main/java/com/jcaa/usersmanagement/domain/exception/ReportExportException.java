package com.jcaa.usersmanagement.domain.exception;

/** No se pudo generar el archivo del reporte. */
public final class ReportExportException extends DomainException {

  private ReportExportException(final String message, final Throwable cause) {
    super(message, cause);
  }

  public static ReportExportException becauseWriteFailed(final String format, final Throwable cause) {
    return new ReportExportException(
        "No se pudo generar el archivo " + format + ". Detalle: " + cause.getMessage(), cause);
  }

  public static ReportExportException becauseFormatNotSupported(final String format) {
    return new ReportExportException(
        "No hay un exportador registrado para el formato " + format + ".", null);
  }
}
