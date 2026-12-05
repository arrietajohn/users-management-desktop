package com.jcaa.usersmanagement.application.service;

import com.jcaa.usersmanagement.application.port.in.ExportReportUseCase;
import com.jcaa.usersmanagement.application.port.out.ReportExporterPort;
import com.jcaa.usersmanagement.domain.enums.ExportFormat;
import com.jcaa.usersmanagement.domain.exception.ReportExportException;
import com.jcaa.usersmanagement.domain.model.ExportedReportModel;
import com.jcaa.usersmanagement.domain.model.QueryResultModel;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Contexto del patron Strategy: recibe todas las estrategias de exportacion, las indexa por formato
 * y en cada llamada usa la que corresponde. Para agregar un formato nuevo (por ejemplo CSV) basta
 * con crear otra implementacion de {@link ReportExporterPort}; este servicio no cambia.
 */
public final class ExportReportService implements ExportReportUseCase {

  private final Map<ExportFormat, ReportExporterPort> strategies = new EnumMap<>(ExportFormat.class);
  private final Path outputDirectory;

  public ExportReportService(final List<ReportExporterPort> exporters, final Path outputDirectory) {
    exporters.forEach(exporter -> strategies.put(exporter.format(), exporter));
    this.outputDirectory = outputDirectory;
  }

  @Override
  public ExportedReportModel export(final QueryResultModel result, final ExportFormat format) {
    final ReportExporterPort strategy = strategies.get(format);
    if (strategy == null) {
      throw ReportExportException.becauseFormatNotSupported(format.getLabel());
    }
    final Path file = strategy.export(result, outputDirectory);
    return new ExportedReportModel(
        file, format, result.getQueryName(), result.rowCount(), LocalDateTime.now());
  }
}
