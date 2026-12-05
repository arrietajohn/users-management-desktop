package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler;

import com.jcaa.usersmanagement.domain.enums.CeaQuery;
import com.jcaa.usersmanagement.domain.enums.ExportFormat;
import com.jcaa.usersmanagement.domain.exception.EmailSenderException;
import com.jcaa.usersmanagement.domain.exception.InvalidQueryParameterException;
import com.jcaa.usersmanagement.domain.exception.ReportDataUnavailableException;
import com.jcaa.usersmanagement.domain.exception.ReportExportException;
import com.jcaa.usersmanagement.domain.model.ExportedReportModel;
import com.jcaa.usersmanagement.domain.model.QueryResultModel;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ConsoleIO;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ResultTablePrinter;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.ReportController;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;

/**
 * Submenu de consultas del CEA 23. Flujo: elegir consulta -> escribir filtro -> ver tabla ->
 * exportar (JSON, Excel, PDF o los tres) -> enviar notificacion por correo.
 *
 * <p>Los fallos se informan por separado: si la base no responde se avisa y se vuelve al menu; si
 * el correo falla, el archivo exportado se conserva y se muestran ambos estados.
 */
@RequiredArgsConstructor
public final class CeaReportsHandler implements OperationHandler {

  private static final String BORDER = "  ==========================================================";
  private static final int ALL_FORMATS = 4;

  private final ReportController reportController;
  private final ConsoleIO console;
  private final ResultTablePrinter tablePrinter;

  @Override
  public void handle() {
    boolean back = false;
    while (!back) {
      printSubmenu();
      final int choice = console.readInt("\n  Consulta: ");
      if (choice == 0) {
        back = true;
        continue;
      }
      final Optional<CeaQuery> query = CeaQuery.fromMenuNumber(choice);
      if (query.isEmpty()) {
        console.println("  Opcion no valida.");
        continue;
      }
      runQueryFlow(query.get());
    }
  }

  private void runQueryFlow(final CeaQuery query) {
    final String parameter =
        query.requiresParameter() ? console.readRequired("  " + query.getParameterLabel() + ": ") : null;
    final QueryResultModel result;
    try {
      result = reportController.runQuery(query, parameter);
    } catch (final InvalidQueryParameterException exception) {
      console.println("  [Filtro no valido] " + exception.getMessage());
      return;
    } catch (final ReportDataUnavailableException exception) {
      console.println("  [ERROR DE CONEXION] " + exception.getMessage());
      console.println("  La base de datos remota no respondio. Se vuelve al menu; intente mas tarde.");
      return;
    }
    tablePrinter.print(result);
    if (result.rowCount() == 0) {
      return;
    }
    final List<ExportedReportModel> exported = exportFlow(result);
    if (!exported.isEmpty()) {
      notifyFlow(exported);
    }
  }

  private List<ExportedReportModel> exportFlow(final QueryResultModel result) {
    console.println();
    console.println("  Exportar resultado: [1] JSON  [2] Excel  [3] PDF  [4] Los tres  [0] No exportar");
    final int option = console.readInt("  Formato: ");
    final List<ExportFormat> formats = new ArrayList<>();
    if (option == ALL_FORMATS) {
      formats.addAll(List.of(ExportFormat.values()));
    } else {
      ExportFormat.fromMenuNumber(option).ifPresent(formats::add);
    }
    final List<ExportedReportModel> exported = new ArrayList<>();
    for (final ExportFormat format : formats) {
      try {
        final ExportedReportModel report = reportController.export(result, format);
        exported.add(report);
        console.println("  Exportacion " + format.getLabel() + ": OK -> " + report.getFile().toAbsolutePath());
      } catch (final ReportExportException exception) {
        console.println("  Exportacion " + format.getLabel() + ": FALLO -> " + exception.getMessage());
      }
    }
    return exported;
  }

  private void notifyFlow(final List<ExportedReportModel> exported) {
    final String answer = console.readOptional("\n  Enviar notificacion por correo? (s/n): ");
    if (!answer.equalsIgnoreCase("s")) {
      console.println("  Notificacion: no solicitada.");
      return;
    }
    for (final ExportedReportModel report : exported) {
      try {
        reportController.notifyReport(report);
        console.println("  Notificacion " + report.getFormat().getLabel() + ": ENVIADA ("
            + report.getRowCount() + " registros)");
      } catch (final EmailSenderException exception) {
        console.println("  Notificacion " + report.getFormat().getLabel() + ": FALLO -> " + exception.getMessage());
        console.println("  El archivo se conservo en: " + report.getFile().toAbsolutePath());
      }
    }
  }

  private void printSubmenu() {
    console.println();
    console.println(BORDER);
    console.println("    Consultas del CEA 23 - Procesos Politicos (base remota)");
    console.println(BORDER);
    for (final CeaQuery query : CeaQuery.values()) {
      console.printf("    [%d] Consulta %d: %s%n", query.getMenuNumber(), query.getCaseNumber(), query.getTitle());
    }
    console.println("    [0] Volver al menu principal");
    console.println(BORDER);
  }
}
