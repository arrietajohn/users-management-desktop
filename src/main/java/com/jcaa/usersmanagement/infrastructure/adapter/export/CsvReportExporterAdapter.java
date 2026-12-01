package com.jcaa.usersmanagement.infrastructure.adapter.export;

import com.jcaa.usersmanagement.application.port.out.report.ReportExporterPort;
import com.jcaa.usersmanagement.application.service.dto.report.ReportColumn;
import com.jcaa.usersmanagement.application.service.dto.report.ReportExportRequest;
import com.jcaa.usersmanagement.application.service.dto.report.ReportExportResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public final class CsvReportExporterAdapter implements ReportExporterPort {
  @Override public String format() { return "csv"; }

  @Override
  public ReportExportResponse export(final ReportExportRequest request) {
    try {
      final Path out = Path.of(request.outputPath());
      if (out.getParent() != null) Files.createDirectories(out.getParent());
      final StringBuilder sb = new StringBuilder();
      final List<ReportColumn> cols = request.report().columns();
      sb.append(cols.stream().map(c -> esc(c.label())).collect(Collectors.joining(","))).append('\n');
      for (final Map<String, Object> row : request.report().rows()) {
        sb.append(cols.stream().map(c -> esc(val(row.get(c.key())))).collect(Collectors.joining(","))).append('\n');
      }
      Files.writeString(out, sb.toString(), StandardCharsets.UTF_8);
      return new ReportExportResponse(format(), out.toAbsolutePath().toString(), request.report().totalRecords());
    } catch (final IOException e) {
      throw new IllegalStateException("Failed to export CSV report", e);
    }
  }

  private static String val(final Object o) { return o == null ? "" : String.valueOf(o); }
  private static String esc(final String s) {
    final String v = s == null ? "" : s;
    if (v.contains(",") || v.contains("\"") || v.contains("\n") || v.contains("\r")) {
      return '"' + v.replace("\"", "\"\"") + '"';
    }
    return v;
  }
}
