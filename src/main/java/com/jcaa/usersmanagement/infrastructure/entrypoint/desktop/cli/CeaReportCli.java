package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli;

import com.jcaa.usersmanagement.application.port.in.CeaReportUseCase;
import com.jcaa.usersmanagement.domain.exception.EmailSenderException;
import com.jcaa.usersmanagement.domain.exception.ReportExportException;
import com.jcaa.usersmanagement.domain.model.ConsultaCeaResultado;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.exception.PersistenceException;
import com.jcaa.usersmanagement.infrastructure.config.ConfigurationException;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.CeaResultPrinter;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ConsoleIO;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.function.Supplier;

/**
 * Menú de consola del CEA "Álbum musical": ejecuta las cinco consultas contra la base remota,
 * permite exportar el resultado (JSON / Excel / PDF) y enviar la notificación por correo.
 *
 * <p>Cada fallo (base remota, exportación, correo) se informa por separado y devuelve al menú.
 */
public final class CeaReportCli {

  private static final String BANNER =
      """
      ==========================================
        CEA Álbum Musical - Consultas y reportes
      ==========================================""";

  private final CeaReportUseCase useCase;
  private final ConsoleIO console;
  private final CeaResultPrinter printer;
  private final String defaultRecipient;

  public CeaReportCli(
      final CeaReportUseCase useCase, final ConsoleIO console, final String defaultRecipient) {
    this.useCase = useCase;
    this.console = console;
    this.printer = new CeaResultPrinter(console);
    this.defaultRecipient = defaultRecipient == null ? "" : defaultRecipient;
  }

  public void start() {
    console.println(BANNER);
    boolean running = true;
    while (running) {
      printMenu();
      switch (console.readInt("\n  Opción: ")) {
        case 1 -> {
          final String genero = console.readRequired("  Género musical (ej. Rock, Pop, Grunge): ");
          runQuery(() -> useCase.consultarObrasPorGenero(genero));
        }
        case 2 -> {
          final int anio = console.readInt("  Año de edición (ej. 1995): ");
          runQuery(() -> useCase.consultarEdicionesPorAnio(anio));
        }
        case 3 -> {
          final String clave = console.readRequired("  Clave del CD (ej. OB-001, CD-001): ");
          runQuery(() -> useCase.consultarPistasPorCd(clave));
        }
        case 4 -> runQuery(useCase::consultarResumenPistasPorCd);
        case 5 -> {
          final LocalDate desde = readDate("  Fecha desde (yyyy-MM-dd): ");
          final LocalDate hasta = readDate("  Fecha hasta (yyyy-MM-dd): ");
          runQuery(() -> useCase.consultarVentasPorPeriodo(desde, hasta));
        }
        case 0 -> running = false;
        default -> console.println("  Opción no válida. Intente nuevamente.");
      }
    }
  }

  private void printMenu() {
    console.println("\n  --- Consultas del CEA (base de datos remota) ---");
    console.println("  1. C1 - Obras por género musical");
    console.println("  2. C2 - Ediciones realizadas en un año");
    console.println("  3. C3 - Pistas de un CD individual");
    console.println("  4. C4 - Resumen de pistas y duración por CD");
    console.println("  5. C5 - Ventas por obra en un período");
    console.println("  0. Volver al menú principal");
  }

  // ── consulta ────────────────────────────────────────────────────────────────────────────────

  private void runQuery(final Supplier<ConsultaCeaResultado> query) {
    try {
      final ConsultaCeaResultado resultado = query.get();
      printer.print(resultado);
      resultActions(resultado);
    } catch (final PersistenceException exception) {
      console.println("\n  [ERROR] No se pudo consultar la base de datos remota.");
      console.println("          " + describe(exception));
      console.println("          Revise la conexión y las credenciales (.env). Vuelve al menú.");
    } catch (final IllegalArgumentException exception) {
      console.println("\n  [ERROR] Entrada inválida: " + exception.getMessage());
    }
  }

  // ── exportación y notificación ──────────────────────────────────────────────────────────────

  private void resultActions(final ConsultaCeaResultado resultado) {
    String lastFormat = null;
    Path lastFile = null;
    boolean inMenu = true;
    while (inMenu) {
      console.println("\n  ¿Qué desea hacer con este resultado?");
      console.println("    1. Exportar a JSON");
      console.println("    2. Exportar a Excel (.xlsx)");
      console.println("    3. Exportar a PDF");
      console.println("    4. Enviar notificación por correo del último reporte exportado");
      console.println("    0. Volver al menú de consultas");
      final int option = console.readInt("\n  Opción: ");
      switch (option) {
        case 1, 2, 3 -> {
          final String format = option == 1 ? "JSON" : option == 2 ? "EXCEL" : "PDF";
          final Path file = export(resultado, format);
          if (file != null) {
            lastFormat = format;
            lastFile = file;
          }
        }
        case 4 -> notifyReport(resultado, lastFormat, lastFile);
        case 0 -> inMenu = false;
        default -> console.println("  Opción no válida. Intente nuevamente.");
      }
    }
  }

  /** @return el archivo creado, o {@code null} si la exportación falló. */
  private Path export(final ConsultaCeaResultado resultado, final String format) {
    try {
      final Path file = useCase.exportar(resultado, format);
      console.println("  [OK] Exportación " + format + " generada: " + file.toAbsolutePath());
      return file;
    } catch (final ReportExportException | IllegalArgumentException exception) {
      console.println("  [ERROR] La exportación " + format + " falló: " + describe(exception));
      return null;
    }
  }

  private void notifyReport(
      final ConsultaCeaResultado resultado, final String format, final Path file) {
    if (format == null) {
      console.println("  [AVISO] Primero exporte el resultado (opción 1, 2 o 3).");
      return;
    }
    final String recipient = askRecipient();
    final String exportStatus = "  Exportación  : OK (" + format + ") -> " + file.toAbsolutePath();
    try {
      useCase.notificarReporte(resultado, format, recipient);
      console.println(exportStatus);
      console.println("  Notificación : ENVIADA a " + recipient);
    } catch (final EmailSenderException | ConfigurationException | IllegalArgumentException exception) {
      console.println(exportStatus);
      console.println("  Notificación : FALLÓ - " + describe(exception));
      console.println("  El archivo exportado se conserva. Puede reintentar con la opción 4.");
    }
  }

  private String askRecipient() {
    if (defaultRecipient.isBlank()) {
      return console.readRequired("  Correo destino: ");
    }
    final String input = console.readOptional("  Correo destino [" + defaultRecipient + "]: ");
    return input.isBlank() ? defaultRecipient : input;
  }

  private LocalDate readDate(final String prompt) {
    while (true) {
      final String raw = console.readRequired(prompt);
      try {
        return LocalDate.parse(raw);
      } catch (final DateTimeParseException ignored) {
        console.println("  Fecha inválida. Use el formato yyyy-MM-dd (ej. 2025-03-31).");
      }
    }
  }

  private static String describe(final Throwable throwable) {
    Throwable root = throwable;
    while (root.getCause() != null && root.getCause() != root) {
      root = root.getCause();
    }
    final String message = throwable.getMessage();
    return root == throwable
        ? message
        : message + " Causa: " + root.getClass().getSimpleName() + ": " + root.getMessage();
  }
}
