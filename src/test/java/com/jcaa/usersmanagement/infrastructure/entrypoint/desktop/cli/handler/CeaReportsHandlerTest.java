package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.jcaa.usersmanagement.domain.enums.CeaQuery;
import com.jcaa.usersmanagement.domain.enums.ExportFormat;
import com.jcaa.usersmanagement.domain.exception.EmailSenderException;
import com.jcaa.usersmanagement.domain.exception.ReportDataUnavailableException;
import com.jcaa.usersmanagement.domain.model.ExportedReportModel;
import com.jcaa.usersmanagement.domain.model.QueryResultModel;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ConsoleIO;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ResultTablePrinter;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.ReportController;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Scanner;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("CeaReportsHandler (submenu de consultas)")
class CeaReportsHandlerTest {

  private final ReportController controller = mock(ReportController.class);
  private final ByteArrayOutputStream output = new ByteArrayOutputStream();

  private CeaReportsHandler handlerWithInput(final String input) {
    final ConsoleIO console = new ConsoleIO(new Scanner(input),
        new PrintStream(output, true, StandardCharsets.UTF_8));
    return new CeaReportsHandler(controller, console, new ResultTablePrinter(console));
  }

  private String out() {
    return output.toString(StandardCharsets.UTF_8);
  }

  private static final QueryResultModel RESULT = new QueryResultModel(
      "Consulta 12 - Votos por candidato", "Comuna: Concepcion", List.of("Candidato", "Votos"),
      List.of(List.of("Carolina Paz Fuentes Morales", "377")), LocalDateTime.now());

  private static ExportedReportModel exported(final ExportFormat format) {
    return new ExportedReportModel(Path.of("reportes", "r." + format.getExtension()), format,
        RESULT.getQueryName(), 1, LocalDateTime.now());
  }

  @Test
  @DisplayName("consulta, exporta a los tres formatos y muestra por separado el fallo del correo")
  void fullFlowWithEmailFailure() {
    when(controller.runQuery(CeaQuery.VOTES_BY_CANDIDATE_IN_COMMUNE, "Concepcion")).thenReturn(RESULT);
    for (final ExportFormat f : ExportFormat.values()) {
      when(controller.export(RESULT, f)).thenReturn(exported(f));
    }
    doThrow(EmailSenderException.becauseSmtpFailed("prueba@correo.com", "Connection refused"))
        .when(controller).notifyReport(any());

    handlerWithInput("5\nConcepcion\n4\ns\n0\n").handle();

    final String text = out();
    assertTrue(text.contains("Carolina Paz Fuentes Morales"));
    assertTrue(text.contains("Exportacion JSON: OK"));
    assertTrue(text.contains("Exportacion Excel: OK"));
    assertTrue(text.contains("Exportacion PDF: OK"));
    assertTrue(text.contains("Notificacion PDF: FALLO"));
    assertTrue(text.contains("El archivo se conservo en:"));
  }

  @Test
  @DisplayName("si la base remota no responde informa el error y vuelve al menu sin exportar")
  void databaseDown() {
    when(controller.runQuery(eq(CeaQuery.TURNOUT_BY_COMMUNE), any()))
        .thenThrow(ReportDataUnavailableException.becauseQueryFailed("Consulta 8",
            new SQLException("Communications link failure")));

    handlerWithInput("3\n0\n").handle();

    assertTrue(out().contains("[ERROR DE CONEXION]"));
    assertTrue(out().contains("Se vuelve al menu"));
    verify(controller, never()).export(any(), any());
  }

  @Test
  @DisplayName("opcion invalida y salida sin exportar ni notificar")
  void invalidOptionAndNoExport() {
    when(controller.runQuery(CeaQuery.TURNOUT_BY_COMMUNE, null)).thenReturn(RESULT);

    handlerWithInput("9\n3\n0\n0\n").handle();

    assertTrue(out().contains("Opcion no valida."));
    verify(controller, never()).export(any(), any());
    verify(controller, never()).notifyReport(any());
  }
}
