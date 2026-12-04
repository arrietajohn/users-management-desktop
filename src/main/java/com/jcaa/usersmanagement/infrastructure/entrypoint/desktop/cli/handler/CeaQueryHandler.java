package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler;

import com.jcaa.usersmanagement.domain.model.QueryReport;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.exception.PersistenceException;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ConsoleIO;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.QueryReportPrinter;
import java.util.function.Supplier;
import lombok.RequiredArgsConstructor;

/**
 * Opcion del menu para una consulta del CEA. La consulta concreta (que filtros pide y que metodo
 * del controlador llama) llega como {@link Supplier}, asi un solo handler sirve para las 5.
 */
@RequiredArgsConstructor
public final class CeaQueryHandler implements OperationHandler {

  private final Supplier<QueryReport> query;
  private final ConsoleIO console;
  private final QueryReportPrinter printer;

  @Override
  public void handle() {
    try {
      printer.print(query.get());
    } catch (final PersistenceException exception) {
      // Si la base de datos remota no responde se informa y se vuelve al menu.
      console.println("  No se pudo consultar la base de datos: " + exception.getMessage());
      console.println("  Revise la conexion a internet o los datos de conexion e intente de nuevo.");
    }
  }
}
