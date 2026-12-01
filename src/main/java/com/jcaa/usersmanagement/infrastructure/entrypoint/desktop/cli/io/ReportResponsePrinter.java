package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io;

import com.jcaa.usersmanagement.application.service.dto.report.ReportColumn;
import com.jcaa.usersmanagement.application.service.dto.report.ReportResult;
import java.util.List;
import java.util.Map;

public final class ReportResponsePrinter {
  private final ConsoleIO console;
  public ReportResponsePrinter(final ConsoleIO console) { this.console = console; }

  public void print(final ReportResult report) {
    console.println();
    console.println("  " + report.code() + " - " + report.name());
    console.println("  Records: " + report.totalRecords());
    final List<ReportColumn> cols = report.columns();
    for (final Map<String, Object> row : report.rows()) {
      console.println("  ----------------------------------------");
      for (final ReportColumn col : cols) {
        final Object v = row.get(col.key());
        console.println("  " + col.label() + ": " + (v == null ? "" : v));
      }
    }
    if (report.rows().isEmpty()) console.println("  (no rows)");
  }
}
