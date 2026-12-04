package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io;

import static org.junit.jupiter.api.Assertions.*;

import com.jcaa.usersmanagement.domain.enums.CeaQuery;
import com.jcaa.usersmanagement.domain.model.QueryReport;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("QueryReportPrinter")
class QueryReportPrinterTest {

  private static final LocalDateTime GENERATED_AT = LocalDateTime.of(2026, 12, 3, 9, 30, 15);

  private ByteArrayOutputStream output;
  private QueryReportPrinter printer;

  @BeforeEach
  void setUp() {
    output = new ByteArrayOutputStream();
    final ConsoleIO console =
        new ConsoleIO(
            new Scanner(""), new PrintStream(output, true, StandardCharsets.UTF_8));
    printer = new QueryReportPrinter(console);
  }

  private String printed() {
    return output.toString(StandardCharsets.UTF_8);
  }

  @Test
  @DisplayName("imprime titulo, filtros, fecha, columnas, filas y total")
  void shouldPrintReportAsTable() {
    final QueryReport report =
        new QueryReport(
            CeaQuery.CASTINGS_BY_CLIENT,
            Map.of("Codigo del cliente", "CLI101"),
            GENERATED_AT,
            List.of("Codigo casting", "Costo"),
            List.of(List.of("LAB07", "2200000.00"), List.of("LAB09", "1800000.00")));

    printer.print(report);

    final String text = printed();
    assertTrue(text.contains("Consulta 1: " + CeaQuery.CASTINGS_BY_CLIENT.getTitle()));
    assertTrue(text.contains("Codigo del cliente: CLI101"));
    assertTrue(text.contains("Generada: 2026-12-03 09:30:15"));
    assertTrue(text.contains("Codigo casting | Costo"));
    assertTrue(text.contains("LAB07          | 2200000.00"));
    assertTrue(text.contains("Total: 2 registro(s)"));
  }

  @Test
  @DisplayName("un reporte sin filas muestra un mensaje en lugar de la tabla")
  void shouldPrintEmptyMessage() {
    final QueryReport report =
        new QueryReport(
            CeaQuery.CANDIDATE_PERFORMANCE, Map.of(), GENERATED_AT, List.of("A"), List.of());

    printer.print(report);

    assertTrue(printed().contains("No se encontraron registros con esos filtros."));
    assertFalse(printed().contains("Total:"));
  }

  @Test
  @DisplayName("recorta las celdas muy largas con puntos suspensivos")
  void shouldTruncateLongCells() {
    final String longValue = "X".repeat(60);
    final QueryReport report =
        new QueryReport(
            CeaQuery.CASTINGS_BY_CLIENT,
            Map.of(),
            GENERATED_AT,
            List.of("Nombre"),
            List.of(List.of(longValue)));

    printer.print(report);

    assertTrue(printed().contains("X".repeat(37) + "..."));
    assertFalse(printed().contains(longValue));
  }
}
