package com.jcaa.usersmanagement.application.service;

import com.jcaa.usersmanagement.application.port.in.NotifyReportUseCase;
import com.jcaa.usersmanagement.application.port.out.EmailSenderPort;
import com.jcaa.usersmanagement.domain.exception.EmailSenderException;
import com.jcaa.usersmanagement.domain.model.EmailDestinationModel;
import com.jcaa.usersmanagement.domain.model.ExportedReportModel;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import lombok.RequiredArgsConstructor;

/**
 * Arma el correo de "reporte generado" y lo envia por el puerto EmailSenderPort (el adaptador SMTP
 * del proyecto). Solo lleva datos del reporte: nombre de la consulta, fecha, formato, cantidad de
 * registros y nombre del archivo. Nunca credenciales ni contrasenas.
 */
@RequiredArgsConstructor
public final class ReportNotificationService implements NotifyReportUseCase {

  private static final String TEMPLATE = "/templates/report-generated.html";
  private static final String SUBJECT = "Reporte generado - %s (%s)";
  private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

  private final EmailSenderPort emailSenderPort;
  private final String recipientEmail;
  private final String recipientName;

  @Override
  public void notifyReportGenerated(final ExportedReportModel report) {
    final Map<String, String> values = new LinkedHashMap<>();
    values.put("name", recipientName);
    values.put("query", report.getQueryName());
    values.put("date", DATE.format(report.getGeneratedAt()));
    values.put("format", report.getFormat().getLabel());
    values.put("rows", String.valueOf(report.getRowCount()));
    values.put("file", report.getFile().getFileName().toString());

    final String body = render(loadTemplate(), values);
    final String subject =
        String.format(SUBJECT, report.getQueryName().split(" - ")[0], report.getFormat().getLabel());
    emailSenderPort.send(new EmailDestinationModel(recipientEmail, recipientName, subject, body));
  }

  private String loadTemplate() {
    try (InputStream in = getClass().getResourceAsStream(TEMPLATE)) {
      if (Objects.isNull(in)) {
        throw EmailSenderException.becauseSendFailed(
            new IllegalStateException("Template not found: " + TEMPLATE));
      }
      return new String(in.readAllBytes(), StandardCharsets.UTF_8);
    } catch (final IOException exception) {
      throw EmailSenderException.becauseSendFailed(exception);
    }
  }

  private static String render(final String template, final Map<String, String> values) {
    String result = template;
    for (final Map.Entry<String, String> entry : values.entrySet()) {
      result = result.replace("{{" + entry.getKey() + "}}", escapeHtml(entry.getValue()));
    }
    return result;
  }

  private static String escapeHtml(final String value) {
    return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
  }
}
