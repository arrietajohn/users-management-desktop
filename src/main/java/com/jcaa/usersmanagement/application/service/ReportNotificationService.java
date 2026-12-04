
package com.jcaa.usersmanagement.application.service;

import com.jcaa.usersmanagement.application.port.out.EmailSenderPort;
import com.jcaa.usersmanagement.domain.model.EmailDestinationModel;
import com.jcaa.usersmanagement.domain.model.QueryResult;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.nio.file.Path;
import java.nio.file.Files;
import java.util.Locale;

public final class ReportNotificationService {

    private final EmailSenderPort emailSenderPort;

    public ReportNotificationService(
            EmailSenderPort emailSenderPort) {

        this.emailSenderPort = emailSenderPort;
    }

    public void notifyReport(
            QueryResult result,
            String format,
            Path file,
            LocalDateTime generatedAt,
            String recipient) {

        if (recipient == null
                || !recipient.matches(
                    "[^\\s@,;]+@[^\\s@,;]+\\.[^\\s@,;]+")) {

            throw new IllegalArgumentException(
                    "Ingrese un correo electronico valido.");
        }

        if (!Files.isRegularFile(file)) {

            throw new IllegalArgumentException(
                    "El archivo del reporte no existe.");
        }

        String date = generatedAt.format(
                DateTimeFormatter.ofPattern(
                        "dd/MM/yyyy HH:mm:ss"));

        String subject =
                "Reporte generado - CEA Servicio Militar";

        String body = """
            <html>
            <body style="font-family:Arial;color:#1f2937">

                <div style="max-width:600px;margin:auto">

                    <div style="background:#172554;color:white;
                                padding:24px">

                        <h2>Sistema de Servicio Militar</h2>

                        <p>Universidad de Cartagena</p>

                    </div>

                    <div style="padding:24px;
                                background:#f3f4f6">

                        <h3>Notificacion de reporte generado</h3>

                        <p>Se ha generado correctamente
                        un nuevo reporte del CEA.</p>

                        <p><b>Consulta:</b> %s</p>

                        <p><b>Fecha:</b> %s</p>

                        <p><b>Formato:</b> %s</p>

                        <p><b>Cantidad de registros:</b> %d</p>

                        <p><b>Archivo:</b> %s</p>

                        <p style="color:green">
                            Exportacion realizada correctamente.
                        </p>

                    </div>

                    <p style="font-size:12px;color:#6b7280">
                        Desarrollo de Software - Unidad 4.
                        Ingenieria de Software.
                    </p>

                </div>

            </body>
            </html>
            """.formatted(
                escapeHtml(result.name()),
                date,
                escapeHtml(format.toUpperCase(Locale.ROOT)),
                result.rowCount(),
                escapeHtml(file.getFileName().toString())
            );

        EmailDestinationModel destination =
                new EmailDestinationModel(
                        recipient,
                        "Destinatario del reporte",
                        subject,
                        body
                );

        emailSenderPort.send(destination);
    }

    private static String escapeHtml(String text) {

        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}
