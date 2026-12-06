package com.jcaa.usersmanagement.infrastructure.config;

import com.jcaa.usersmanagement.application.port.in.CeaReportUseCase;
import com.jcaa.usersmanagement.application.port.out.CeaQueryPort;
import com.jcaa.usersmanagement.application.port.out.EmailSenderPort;
import com.jcaa.usersmanagement.application.port.out.ReportExporterStrategy;
import com.jcaa.usersmanagement.application.service.CeaReportService;
import com.jcaa.usersmanagement.application.service.ReportNotificationService;
import com.jcaa.usersmanagement.infrastructure.adapter.email.JavaMailEmailSenderAdapter;
import com.jcaa.usersmanagement.infrastructure.adapter.export.ExcelReportExporter;
import com.jcaa.usersmanagement.infrastructure.adapter.export.JsonReportExporter;
import com.jcaa.usersmanagement.infrastructure.adapter.export.PdfReportExporter;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.repository.CeaAlbumMusicalJdbcAdapter;
import java.util.List;

/**
 * Ensambla el CEA: adaptador JDBC remoto, estrategias de exportación y notificación SMTP. No abre
 * conexiones al construirse: la base remota se consulta solo al ejecutar cada consulta, y el SMTP
 * solo al enviar una notificación, de modo que un servicio caído no impide usar el resto.
 */
public final class CeaDependencyContainer {

  private final CeaReportUseCase reportUseCase;
  private final String defaultRecipient;

  /** @throws ConfigurationException si faltan las variables de la base de datos */
  public CeaDependencyContainer() {
    final ExternalEnvConfig env = ExternalEnvConfig.load();

    final CeaQueryPort queryPort = new CeaAlbumMusicalJdbcAdapter(env.databaseConfig());

    final List<ReportExporterStrategy> exporters =
        List.of(new JsonReportExporter(), new ExcelReportExporter(), new PdfReportExporter());

    // El adaptador SMTP se crea al enviar: si faltan variables SMTP, solo falla la notificación.
    final EmailSenderPort emailSender =
        destination -> new JavaMailEmailSenderAdapter(env.smtpConfig()).send(destination);

    this.reportUseCase =
        new CeaReportService(
            queryPort, exporters, env.reportsDirectory(), new ReportNotificationService(emailSender));
    this.defaultRecipient = env.notificationRecipient();
  }

  public CeaReportUseCase reportUseCase() {
    return reportUseCase;
  }

  public String defaultRecipient() {
    return defaultRecipient;
  }
}
