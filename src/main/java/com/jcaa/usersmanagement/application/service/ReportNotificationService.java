package com.jcaa.usersmanagement.application.service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import com.jcaa.usersmanagement.application.model.ReportData;
import com.jcaa.usersmanagement.application.port.out.EmailSenderPort;
import com.jcaa.usersmanagement.domain.model.EmailDestinationModel;

public final class ReportNotificationService {

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    private final EmailSenderPort emailSenderPort;

    public ReportNotificationService(final EmailSenderPort emailSenderPort) {
        this.emailSenderPort = emailSenderPort;
    }

    public void sendNotification(
            final String destinationEmail,
            final String destinationName,
            final ReportData reportData,
            final String format) {

        final String date = LocalDateTime.now().format(DATE_FORMAT);
        final int recordCount = reportData.rows().size();

        final String subject = "Reporte generado: " + reportData.title();

        final String body = """
                <html>
                <body>
                    <h2>Notificación de generación de reporte</h2>
                    <p>Se ha generado un reporte desde la aplicación.</p>
                    <ul>
                        <li><strong>Consulta:</strong> %s</li>
                        <li><strong>Fecha:</strong> %s</li>
                        <li><strong>Formato:</strong> %s</li>
                        <li><strong>Cantidad de registros:</strong> %d</li>
                    </ul>
                    <p>Este es un mensaje automático.</p>
                </body>
                </html>
                """.formatted(
                reportData.title(),
                date,
                format.toUpperCase(),
                recordCount
        );

        final EmailDestinationModel destination =
                new EmailDestinationModel(
                        destinationEmail,
                        destinationName,
                        subject,
                        body
                );

        emailSenderPort.send(destination);
    }
}