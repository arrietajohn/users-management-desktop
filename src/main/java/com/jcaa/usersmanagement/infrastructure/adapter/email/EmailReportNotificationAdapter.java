package com.jcaa.usersmanagement.infrastructure.adapter.email;

import com.jcaa.usersmanagement.application.port.out.EmailSenderPort;
import com.jcaa.usersmanagement.application.port.out.report.ReportNotificationPort;
import com.jcaa.usersmanagement.application.service.dto.report.ReportNotificationRequest;
import com.jcaa.usersmanagement.domain.model.EmailDestinationModel;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class EmailReportNotificationAdapter implements ReportNotificationPort {
  private final EmailSenderPort emailSenderPort;
  private final String senderName;

  public EmailReportNotificationAdapter(final EmailSenderPort emailSenderPort, final String senderName) {
    this.emailSenderPort = emailSenderPort;
    this.senderName = senderName == null || senderName.isBlank() ? "Users Management" : senderName;
  }

  @Override
  public void notify(final ReportNotificationRequest request) {
    final String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    final String subject = "Reporte generado: " + request.queryName();
    final String body = String.join("\n",
        "Se generó un reporte desde la aplicación de consola.",
        "Consulta: " + request.queryName(),
        "Fecha: " + date,
        "Formato: " + request.format(),
        "Cantidad de registros: " + request.recordCount());
    emailSenderPort.send(new EmailDestinationModel(request.recipientEmail(), senderName, subject, body));
  }
}
