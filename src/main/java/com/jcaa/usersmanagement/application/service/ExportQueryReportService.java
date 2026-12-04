package com.jcaa.usersmanagement.application.service;

import com.jcaa.usersmanagement.application.port.in.ExportQueryReportUseCase;
import com.jcaa.usersmanagement.application.port.out.ReportExporterPort;
import com.jcaa.usersmanagement.application.port.out.SaveExportFilePort;
import com.jcaa.usersmanagement.domain.enums.ExportFormat;
import com.jcaa.usersmanagement.domain.exception.ReportExportException;
import com.jcaa.usersmanagement.domain.model.ExportedReport;
import com.jcaa.usersmanagement.domain.model.QueryReport;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Contexto del patron Strategy: recibe todas las estrategias de exportacion, elige la del formato
 * pedido, genera el contenido y lo guarda con un nombre que identifica la consulta y la fecha.
 */
public final class ExportQueryReportService implements ExportQueryReportUseCase {

  private static final DateTimeFormatter FILE_DATE_FORMAT =
      DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");
  private static final String FILE_NAME_FORMAT = "consulta%d_%s.%s";

  private final Map<ExportFormat, ReportExporterPort> exporters;
  private final SaveExportFilePort saveExportFilePort;
  private final Clock clock;

  public ExportQueryReportService(
      final List<ReportExporterPort> exporters,
      final SaveExportFilePort saveExportFilePort,
      final Clock clock) {
    final Map<ExportFormat, ReportExporterPort> byFormat = new EnumMap<>(ExportFormat.class);
    for (final ReportExporterPort exporter : exporters) {
      if (byFormat.put(exporter.getFormat(), exporter) != null) {
        throw new IllegalArgumentException(
            "more than one exporter registered for format " + exporter.getFormat());
      }
    }
    this.exporters = Collections.unmodifiableMap(byFormat);
    this.saveExportFilePort = Objects.requireNonNull(saveExportFilePort);
    this.clock = Objects.requireNonNull(clock);
  }

  @Override
  public ExportedReport execute(final QueryReport report, final ExportFormat format) {
    Objects.requireNonNull(report, "report must not be null");
    Objects.requireNonNull(format, "format must not be null");

    final ReportExporterPort exporter = exporters.get(format);
    if (exporter == null) {
      throw ReportExportException.becauseNoExporter(format.getDisplayName());
    }

    final LocalDateTime exportedAt = LocalDateTime.now(clock);
    final String fileName =
        String.format(
            FILE_NAME_FORMAT,
            report.getQuery().getNumber(),
            exportedAt.format(FILE_DATE_FORMAT),
            format.getExtension());
    final String location = saveExportFilePort.save(fileName, exporter.export(report));

    return new ExportedReport(
        report.getQuery(), format, location, report.getRowCount(), exportedAt);
  }
}
