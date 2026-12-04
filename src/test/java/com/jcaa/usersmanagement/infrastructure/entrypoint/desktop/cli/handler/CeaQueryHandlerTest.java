package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.jcaa.usersmanagement.domain.enums.CeaQuery;
import com.jcaa.usersmanagement.domain.enums.ExportFormat;
import com.jcaa.usersmanagement.domain.exception.ReportExportException;
import com.jcaa.usersmanagement.domain.model.ExportedReport;
import com.jcaa.usersmanagement.domain.model.QueryReport;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.exception.PersistenceException;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ConsoleIO;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.QueryReportPrinter;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.CeaQueryController;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.function.Supplier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@DisplayName("CeaQueryHandler")
@ExtendWith(MockitoExtension.class)
class CeaQueryHandlerTest {

  private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 3, 10, 0);
  private static final QueryReport REPORT =
      new QueryReport(
          CeaQuery.PRESENTIAL_CASTINGS_WITH_TESTS,
          Map.of("Minimo de pruebas", "1"),
          NOW,
          List.of("Codigo casting"),
          List.of(List.of("CAS101")));

  @Mock private CeaQueryController controller;

  private final ByteArrayOutputStream output = new ByteArrayOutputStream();

  private ConsoleIO consoleWithInput(final String input) {
    return new ConsoleIO(
        new Scanner(input), new PrintStream(output, true, StandardCharsets.UTF_8));
  }

  private CeaQueryHandler handler(final String input, final Supplier<QueryReport> query) {
    final ConsoleIO console = consoleWithInput(input);
    return new CeaQueryHandler(query, controller, console, new QueryReportPrinter(console));
  }

  private String printed() {
    return output.toString(StandardCharsets.UTF_8);
  }

  @Test
  @DisplayName("muestra el reporte y no exporta si el usuario elige 0")
  void shouldPrintReportWithoutExport() {
    handler("0\n", () -> REPORT).handle();

    assertTrue(printed().contains("CAS101"));
    assertTrue(printed().contains("Total: 1 registro(s)"));
    verify(controller, never()).export(any(), any());
  }

  @Test
  @DisplayName("exporta en el formato elegido y muestra donde quedo el archivo")
  void shouldExportInSelectedFormat() {
    when(controller.export(REPORT, ExportFormat.EXCEL))
        .thenReturn(
            new ExportedReport(
                REPORT.getQuery(), ExportFormat.EXCEL, "exports/consulta5.xlsx", 1, NOW));

    handler("9\n2\n", () -> REPORT).handle();

    assertTrue(printed().contains("Opcion invalida"));
    assertTrue(printed().contains("Exportacion: OK. 1 registro(s) en exports/consulta5.xlsx"));
  }

  @Test
  @DisplayName("si la exportacion falla lo informa sin lanzar la excepcion")
  void shouldReportExportFailure() {
    when(controller.export(REPORT, ExportFormat.PDF))
        .thenThrow(
            ReportExportException.becauseSaveFailed(
                "consulta5.pdf", new IOException("disco lleno")));

    assertDoesNotThrow(handler("3\n", () -> REPORT)::handle);
    assertTrue(printed().contains("Exportacion: FALLO."));
    assertTrue(printed().contains("disco lleno"));
  }

  @Test
  @DisplayName("si la base de datos falla informa el error y no ofrece exportar")
  void shouldReportDatabaseFailure() {
    final CeaQueryHandler handler =
        handler(
            "",
            () -> {
              throw PersistenceException.becauseQueryFailed(
                  CeaQuery.CLIENT_PROFITABILITY.getTitle(), new SQLException("timeout"));
            });

    assertDoesNotThrow(handler::handle);
    assertTrue(printed().contains("No se pudo consultar la base de datos"));
    assertTrue(printed().contains(CeaQuery.CLIENT_PROFITABILITY.getTitle()));
    assertFalse(printed().contains("Exportar resultado"));
  }
}
