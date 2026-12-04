package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler;

import com.jcaa.usersmanagement.domain.enums.ExportFormat;
import com.jcaa.usersmanagement.domain.exception.ReportExportException;
import com.jcaa.usersmanagement.domain.model.ExportedReport;
import com.jcaa.usersmanagement.domain.model.QueryReport;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.exception.PersistenceException;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ConsoleIO;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.QueryReportPrinter;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.CeaQueryController;
import java.util.Optional;
import java.util.function.Supplier;
import lombok.RequiredArgsConstructor;

/**
 * Opcion del menu para una consulta del CEA. La consulta concreta (que filtros pide y que metodo
 * del controlador llama) llega como {@link Supplier}, asi un solo handler sirve para las 5.
 * Despues de mostrar el resultado ofrece exportarlo a JSON, Excel o PDF.
 */
@RequiredArgsConstructor
public final class CeaQueryHandler implements OperationHandler {

  private static final int NO_EXPORT = 0;

  private final Supplier<QueryReport> query;
  private final CeaQueryController controller;
  private final ConsoleIO console;
  private final QueryReportPrinter printer;

  @Override
  public void handle() {
    final QueryReport report;
    try {
      report = query.get();
    } catch (final PersistenceException exception) {
      // Si la base de datos remota no responde se informa y se vuelve al menu.
      console.println("  No se pudo consultar la base de datos: " + exception.getMessage());
      console.println("  Revise la conexion a internet o los datos de conexion e intente de nuevo.");
      return;
    }
    printer.print(report);
    askForExport(report);
  }

  private void askForExport(final QueryReport report) {
    final Optional<ExportFormat> format = readFormat();
    if (format.isEmpty()) {
      return;
    }
    try {
      final ExportedReport exported = controller.export(report, format.get());
      console.printf(
          "  Exportacion: OK. %d registro(s) en %s%n",
          exported.getRecordCount(), exported.getFileLocation());
    } catch (final ReportExportException exception) {
      console.println("  Exportacion: FALLO. " + exception.getMessage());
    }
  }

  private Optional<ExportFormat> readFormat() {
    console.println();
    console.println("  Exportar resultado:");
    for (final ExportFormat format : ExportFormat.values()) {
      console.printf("    [%d] %s%n", format.getNumber(), format.getDisplayName());
    }
    console.printf("    [%d] No exportar%n", NO_EXPORT);
    while (true) {
      final int choice = console.readInt("  Formato: ");
      if (choice == NO_EXPORT) {
        return Optional.empty();
      }
      final Optional<ExportFormat> format = ExportFormat.fromNumber(choice);
      if (format.isPresent()) {
        return format;
      }
      console.println("  Opcion invalida. Intente de nuevo.");
    }
  }
}
