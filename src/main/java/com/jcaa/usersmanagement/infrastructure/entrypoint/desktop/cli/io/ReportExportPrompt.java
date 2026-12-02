package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io;

import java.io.IOException;
import java.nio.file.Path;

import com.jcaa.usersmanagement.application.model.ReportData;
import com.jcaa.usersmanagement.application.service.ExportReportService;
import com.jcaa.usersmanagement.application.service.ReportNotificationService;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class ReportExportPrompt {

    private final ConsoleIO console;
    private final ExportReportService exportReportService;
    private final ReportNotificationService reportNotificationService;

    public void exportIfRequested(final ReportData reportData) {

        console.println("\n¿Desea exportar los resultados?");
        final String answer =
                console.readOptional("Ingrese S para sí o N para no: ");

        if (!answer.equalsIgnoreCase("S")
                && !answer.equalsIgnoreCase("SI")) {
            console.println("No se realizará la exportación.");
            return;
        }

        final String format = selectFormat();
        final String extension = getExtension(format);

        final String requestedPath =
                console.readRequired(
                        "Ingrese la ruta y nombre del archivo: ");

        final Path outputPath = buildOutputPath(
                requestedPath, extension);

        final Path exportedFile;

        try {
            exportedFile = exportReportService.execute(
                    reportData,
                    format,
                    outputPath
            );

            console.println("\nReporte exportado correctamente.");
            console.println("Ubicación: "
                    + exportedFile.toAbsolutePath());

        } catch (final IOException exception) {
            console.println(
                    "No fue posible generar el archivo: "
                            + exception.getMessage()
            );
            return;
        }

        notifyByEmail(reportData, format);
    }

    private void notifyByEmail(
            final ReportData reportData,
            final String format) {

        console.println("\n¿Desea enviar una notificación por correo?");
        final String answer =
                console.readOptional("Ingrese S para sí o N para no: ");

        if (!answer.equalsIgnoreCase("S")
                && !answer.equalsIgnoreCase("SI")) {
            console.println("No se enviará ninguna notificación.");
            return;
        }

        final String destinationName =
                console.readRequired("Nombre del destinatario: ");

        final String destinationEmail =
                console.readRequired("Correo electrónico de destino: ");

        try {
            reportNotificationService.sendNotification(
                    destinationEmail,
                    destinationName,
                    reportData,
                    format
            );

            console.println("Notificación enviada correctamente.");

        } catch (final RuntimeException exception) {
            console.println(
                    "El reporte se exportó correctamente, "
                            + "pero no fue posible enviar el correo: "
                            + exception.getMessage()
            );
        }
    }

    private String selectFormat() {

        console.println("\nSeleccione el formato de exportación:");
        console.println("[1] JSON");
        console.println("[2] Excel (.xlsx)");
        console.println("[3] PDF");

        while (true) {
            final int option =
                    console.readInt("Opción: ");

            switch (option) {
                case 1:
                    return "JSON";
                case 2:
                    return "EXCEL";
                case 3:
                    return "PDF";
                default:
                    console.println(
                            "Opción inválida. Seleccione 1, 2 o 3.");
            }
        }
    }

    private String getExtension(final String format) {

        return switch (format) {
            case "JSON" -> ".json";
            case "EXCEL" -> ".xlsx";
            case "PDF" -> ".pdf";
            default -> throw new IllegalArgumentException(
                    "Formato no soportado: " + format);
        };
    }

    private Path buildOutputPath(
            final String requestedPath,
            final String extension
    ) {

        final String path = requestedPath.toLowerCase();

        if (path.endsWith(extension)) {
            return Path.of(requestedPath);
        }

        return Path.of(requestedPath + extension);
    }
}