package com.jcaa.usersmanagement.domain.exception;

public final class ReportExportException extends DomainException {

  private static final String MESSAGE_EXPORT_FAILED =
      "No se pudo exportar el reporte en formato %s.";

  private ReportExportException(final String message, final Throwable cause) {
    super(message, cause);
  }

  public static ReportExportException becauseExportFailed(
      final String formato, final Throwable cause) {
    return new ReportExportException(String.format(MESSAGE_EXPORT_FAILED, formato), cause);
  }
}
