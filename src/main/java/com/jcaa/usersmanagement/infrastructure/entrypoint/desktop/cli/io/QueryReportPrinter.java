package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io;

import com.jcaa.usersmanagement.domain.model.QueryReport;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;

/** Muestra un {@link QueryReport} en consola como una tabla con encabezado y total de registros. */
@RequiredArgsConstructor
public final class QueryReportPrinter {

  private static final int MAX_CELL_WIDTH = 40;
  private static final String ELLIPSIS = "...";
  private static final String COLUMN_SEPARATOR = " | ";
  private static final DateTimeFormatter DATE_FORMAT =
      DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

  private final ConsoleIO console;

  public void print(final QueryReport report) {
    console.println();
    console.printf("  Consulta %d: %s%n", report.getQuery().getNumber(), report.getTitle());
    report.getFilters().forEach((name, value) -> console.printf("  %s: %s%n", name, value));
    console.printf("  Generada: %s%n", report.getGeneratedAt().format(DATE_FORMAT));

    if (report.isEmpty()) {
      console.println("  No se encontraron registros con esos filtros.");
      return;
    }

    final List<Integer> widths = columnWidths(report);
    final String header = formatRow(report.getColumns(), widths);
    final String line = "  " + "-".repeat(header.length() - 2);
    console.println(line);
    console.println(header);
    console.println(line);
    report.getRows().forEach(row -> console.println(formatRow(row, widths)));
    console.println(line);
    console.printf("  Total: %d registro(s)%n", report.getRowCount());
  }

  private static List<Integer> columnWidths(final QueryReport report) {
    final List<Integer> widths = new ArrayList<>();
    for (int column = 0; column < report.getColumns().size(); column++) {
      int width = report.getColumns().get(column).length();
      for (final List<String> row : report.getRows()) {
        width = Math.max(width, row.get(column).length());
      }
      widths.add(Math.min(width, MAX_CELL_WIDTH));
    }
    return widths;
  }

  private static String formatRow(final List<String> values, final List<Integer> widths) {
    final List<String> cells = new ArrayList<>();
    for (int column = 0; column < values.size(); column++) {
      final int width = widths.get(column);
      cells.add(String.format("%-" + width + "s", fit(values.get(column), width)));
    }
    return "  " + cells.stream().collect(Collectors.joining(COLUMN_SEPARATOR));
  }

  private static String fit(final String value, final int width) {
    if (value.length() <= width) {
      return value;
    }
    return value.substring(0, width - ELLIPSIS.length()) + ELLIPSIS;
  }
}
