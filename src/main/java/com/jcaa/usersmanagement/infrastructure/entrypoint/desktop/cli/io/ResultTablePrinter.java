package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io;

import com.jcaa.usersmanagement.domain.model.QueryResultModel;
import java.time.format.DateTimeFormatter;
import java.util.List;
import lombok.RequiredArgsConstructor;

/** Imprime el resultado de una consulta como tabla de texto en la consola. */
@RequiredArgsConstructor
public final class ResultTablePrinter {

  private static final int MAX_WIDTH = 38;
  private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

  private final ConsoleIO console;

  public void print(final QueryResultModel result) {
    console.println();
    console.println("  " + result.getQueryName());
    console.println("  Filtro: " + result.getFilter() + "   |   Ejecutada: " + DATE.format(result.getExecutedAt()));
    if (result.rowCount() == 0) {
      console.println("  (Sin registros para ese filtro)");
      return;
    }
    final List<String> columns = result.getColumns();
    final int[] widths = new int[columns.size()];
    for (int c = 0; c < columns.size(); c++) {
      widths[c] = columns.get(c).length();
      for (final List<String> row : result.getRows()) {
        widths[c] = Math.max(widths[c], row.get(c).length());
      }
      widths[c] = Math.min(widths[c], MAX_WIDTH);
    }
    final String line = separator(widths);
    console.println(line);
    console.println(format(columns, widths));
    console.println(line);
    for (final List<String> row : result.getRows()) {
      console.println(format(row, widths));
    }
    console.println(line);
    console.println("  " + result.rowCount() + (result.rowCount() == 1 ? " registro" : " registros"));
  }

  private static String separator(final int[] widths) {
    final StringBuilder sb = new StringBuilder("  +");
    for (final int w : widths) {
      sb.append("-".repeat(w + 2)).append('+');
    }
    return sb.toString();
  }

  private static String format(final List<String> values, final int[] widths) {
    final StringBuilder sb = new StringBuilder("  |");
    for (int c = 0; c < widths.length; c++) {
      String v = values.get(c);
      if (v.length() > widths[c]) {
        v = v.substring(0, widths[c] - 1) + "~";
      }
      final boolean number = v.matches("-?\\d+(\\.\\d+)?");
      sb.append(' ').append(number ? pad(v, widths[c], true) : pad(v, widths[c], false)).append(" |");
    }
    return sb.toString();
  }

  private static String pad(final String value, final int width, final boolean right) {
    final String spaces = " ".repeat(width - value.length());
    return right ? spaces + value : value + spaces;
  }
}
