package com.jcaa.usersmanagement.domain.exception;

/** El resultado de una consulta no se pudo convertir al formato pedido o guardar en disco. */
public final class ReportExportException extends DomainException {

  private static final String MESSAGE_FORMAT_FAILED = "No se pudo generar el archivo %s: %s";
  private static final String MESSAGE_SAVE_FAILED = "No se pudo guardar el archivo '%s': %s";
  private static final String MESSAGE_NO_EXPORTER = "No hay un exportador para el formato %s.";

  private ReportExportException(final String message) {
    super(message);
  }

  private ReportExportException(final String message, final Throwable cause) {
    super(message, cause);
  }

  public static ReportExportException becauseFormatFailed(
      final String formatName, final Throwable cause) {
    return new ReportExportException(
        String.format(MESSAGE_FORMAT_FAILED, formatName, cause.getMessage()), cause);
  }

  public static ReportExportException becauseSaveFailed(
      final String fileName, final Throwable cause) {
    return new ReportExportException(
        String.format(MESSAGE_SAVE_FAILED, fileName, cause.getMessage()), cause);
  }

  public static ReportExportException becauseNoExporter(final String formatName) {
    return new ReportExportException(String.format(MESSAGE_NO_EXPORTER, formatName));
  }
}
