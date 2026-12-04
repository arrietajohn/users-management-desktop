package com.jcaa.usersmanagement.application.port.out;

import com.jcaa.usersmanagement.domain.enums.ExportFormat;
import com.jcaa.usersmanagement.domain.model.QueryReport;

/**
 * Contrato comun del patron Strategy: cada formato (JSON, Excel, PDF) tiene su propia
 * implementacion y el servicio elige cual usar segun {@link #getFormat()}.
 */
public interface ReportExporterPort {

  ExportFormat getFormat();

  /**
   * Convierte el reporte al formato de esta estrategia.
   *
   * @throws com.jcaa.usersmanagement.domain.exception.ReportExportException si no se pudo generar
   */
  byte[] export(QueryReport report);
}
