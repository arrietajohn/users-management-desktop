
package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli;

import com.jcaa.usersmanagement.application.port.in.MilitaryQueryUseCase;
import com.jcaa.usersmanagement.application.service.ReportExportService;
import com.jcaa.usersmanagement.application.service.ReportNotificationService;
import com.jcaa.usersmanagement.domain.model.QueryResult;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Scanner;

public final class MilitaryQueryCli {

    private final MilitaryQueryUseCase useCase;
    private final ReportExportService exportService;
    private final ReportNotificationService notificationService;
    private final Scanner scanner;

    public MilitaryQueryCli(
            MilitaryQueryUseCase useCase,
            ReportExportService exportService,
            ReportNotificationService notificationService,
            Scanner scanner) {

        this.useCase = useCase;
        this.exportService = exportService;
        this.notificationService = notificationService;
        this.scanner = scanner;
    }

    private record GeneratedReport(
            Path file,
            String format,
            LocalDateTime generatedAt) {
    }

    public void start() {

        boolean running = true;

        while (running) {

            System.out.println("\n======================================");
            System.out.println("     CONSULTAS DEL SERVICIO MILITAR");
            System.out.println("======================================");
            System.out.println("1. Listar batallones");
            System.out.println("2. Consultar informacion de un soldado");
            System.out.println("3. Soldados de la Fuerza Aerea");
            System.out.println("4. Entrenamientos del ultimo mes");
            System.out.println("5. Estadisticas de Infanteria");
            System.out.println("0. Regresar");
            System.out.print("Seleccione una opcion: ");

            String option = scanner.nextLine().trim();

            try {

                QueryResult result = null;

                switch (option) {

                    case "1" ->
                        result = useCase.listBattalions();

                    case "2" -> {

                        System.out.print("ID del soldado: ");

                        String id = scanner.nextLine().trim();

                        result = useCase.findSoldier(id);
                    }

                    case "3" -> {

                        System.out.print("Codigo de unidad: ");

                        String code = scanner.nextLine().trim();

                        result = useCase.findAirForceSoldiers(code);
                    }

                    case "4" ->
                        result = useCase.listLastMonthTraining();

                    case "5" ->
                        result = useCase.infantryStatistics();

                    case "0" -> running = false;

                    default ->
                        System.out.println("Opcion no valida.");
                }

                if (result != null) {

                    printResult(result);

                    exportMenu(result);
                }

            } catch (IllegalArgumentException |
                     IllegalStateException e) {

                System.out.println("ERROR: " + e.getMessage());

                System.out.println(
                        "Regresando al menu de consultas.");
            }
        }
    }

    private void printResult(QueryResult result) {

        System.out.println("\n======================================");
        System.out.println(result.name().toUpperCase());
        System.out.println("======================================");

        if (result.isEmpty()) {

            System.out.println("No se encontraron registros.");

            return;
        }

        int recordNumber = 1;

        for (List<Object> row : result.rows()) {

            System.out.println("\nRegistro " + recordNumber++);

            for (int i = 0; i < result.columns().size(); i++) {

                System.out.println(
                        result.columns().get(i)
                        + ": "
                        + row.get(i));
            }

            System.out.println("--------------------------------------");
        }

        System.out.println(
                "Total de registros: " + result.rowCount());
    }

    private void exportMenu(QueryResult result) {

        GeneratedReport lastReport = null;

        while (true) {

            System.out.println("\n======================================");
            System.out.println("       EXPORTACION DE REPORTES");
            System.out.println("======================================");
            System.out.println("1. Exportar a JSON");
            System.out.println("2. Exportar a Excel");
            System.out.println("3. Exportar a PDF");
            System.out.println("4. Notificar reporte por correo");
            System.out.println("0. Regresar");

            if (lastReport != null) {

                System.out.println(
                        "\nUltimo reporte generado: "
                        + lastReport.file().getFileName());
            }

            System.out.print("Seleccione una opcion: ");

            String option = scanner.nextLine().trim();

            if ("0".equals(option)) {
                return;
            }

            if ("4".equals(option)) {

                if (lastReport == null) {

                    System.out.println(
                        "Primero debe generar un reporte.");

                    continue;
                }

                notifyReport(result, lastReport);

                continue;
            }

            String format = switch (option) {

                case "1" -> "json";
                case "2" -> "xlsx";
                case "3" -> "pdf";
                default -> null;
            };

            if (format == null) {

                System.out.println("Opcion no valida.");

                continue;
            }

            try {

                Path file = exportService.export(
                        result, format);

                lastReport = new GeneratedReport(
                        file,
                        format,
                        LocalDateTime.now()
                );

                System.out.println(
                        "\nReporte generado correctamente.");

                System.out.println(
                        "Formato: " + format.toUpperCase());

                System.out.println(
                        "Registros: " + result.rowCount());

                System.out.println("Archivo: " + file);

            } catch (IOException | RuntimeException e) {

                System.out.println(
                        "No se pudo generar el reporte.");

                System.out.println(
                        "Puede intentar con otro formato.");
            }
        }
    }

    private void notifyReport(
            QueryResult result,
            GeneratedReport report) {

        System.out.print(
                "Ingrese el correo del destinatario: ");

        String recipient = scanner.nextLine().trim();

        try {

            notificationService.notifyReport(
                    result,
                    report.format(),
                    report.file(),
                    report.generatedAt(),
                    recipient
            );

            System.out.println("\nEstado de exportacion: EXITOSO");
            System.out.println("Estado de notificacion: ENVIADA");
            System.out.println("Destinatario: " + recipient);
            System.out.println("Archivo: " + report.file());

        } catch (IllegalArgumentException e) {

            System.out.println(e.getMessage());

            System.out.println(
                    "El reporte generado se conserva.");

        } catch (RuntimeException e) {

    System.out.println("\nEstado de exportacion: EXITOSO");
    System.out.println("Estado de notificacion: FALLIDA");

    System.out.println("El reporte se conserva en: "
            + report.file());

    System.out.println("Puede intentar nuevamente.");
}
    }
}
