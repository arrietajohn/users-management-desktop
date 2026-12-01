package com.jcaa.usersmanagement.application.service.report;

import com.jcaa.usersmanagement.application.port.out.report.ReportExporterPort;
import com.jcaa.usersmanagement.application.service.dto.report.ReportExportRequest;
import com.jcaa.usersmanagement.application.service.dto.report.ReportExportResponse;
import java.util.Locale;
import java.util.Map;

public final class ReportExportService {
  private final Map<String, ReportExporterPort> exporters;

  public ReportExportService(final Map<String, ReportExporterPort> exporters) {
    this.exporters = exporters;
  }

  public ReportExportResponse export(final ReportExportRequest request) {
    final String key = request.format() == null ? "" : request.format().trim().toLowerCase(Locale.ROOT);
    final ReportExporterPort exporter = exporters.get(key);
    if (exporter == null) {
      throw new IllegalArgumentException("Unsupported export format: " + request.format());
    }
    return exporter.export(request);
  }
}
