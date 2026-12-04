package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler;

import static org.junit.jupiter.api.Assertions.*;

import com.jcaa.usersmanagement.domain.enums.CeaQuery;
import com.jcaa.usersmanagement.domain.model.QueryReport;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.exception.PersistenceException;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ConsoleIO;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.QueryReportPrinter;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("CeaQueryHandler")
class CeaQueryHandlerTest {

  private ByteArrayOutputStream output;
  private ConsoleIO console;
  private QueryReportPrinter printer;

  @BeforeEach
  void setUp() {
    output = new ByteArrayOutputStream();
    console =
        new ConsoleIO(new Scanner(""), new PrintStream(output, true, StandardCharsets.UTF_8));
    printer = new QueryReportPrinter(console);
  }

  private String printed() {
    return output.toString(StandardCharsets.UTF_8);
  }

  @Test
  @DisplayName("ejecuta la consulta y muestra el reporte")
  void shouldPrintReport() {
    final QueryReport report =
        new QueryReport(
            CeaQuery.PRESENTIAL_CASTINGS_WITH_TESTS,
            Map.of("Minimo de pruebas", "1"),
            LocalDateTime.of(2026, 12, 3, 10, 0),
            List.of("Codigo casting"),
            List.of(List.of("CAS101")));

    new CeaQueryHandler(() -> report, console, printer).handle();

    assertTrue(printed().contains("CAS101"));
    assertTrue(printed().contains("Total: 1 registro(s)"));
  }

  @Test
  @DisplayName("si la base de datos falla informa el error y no lanza la excepcion")
  void shouldReportDatabaseFailure() {
    final CeaQueryHandler handler =
        new CeaQueryHandler(
            () -> {
              throw PersistenceException.becauseQueryFailed(
                  CeaQuery.CLIENT_PROFITABILITY.getTitle(), new SQLException("timeout"));
            },
            console,
            printer);

    assertDoesNotThrow(handler::handle);
    assertTrue(printed().contains("No se pudo consultar la base de datos"));
    assertTrue(printed().contains(CeaQuery.CLIENT_PROFITABILITY.getTitle()));
  }
}
