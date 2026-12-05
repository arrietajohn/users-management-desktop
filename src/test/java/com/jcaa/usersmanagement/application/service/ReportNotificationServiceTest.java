package com.jcaa.usersmanagement.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;

import com.jcaa.usersmanagement.application.port.out.EmailSenderPort;
import com.jcaa.usersmanagement.domain.enums.ExportFormat;
import com.jcaa.usersmanagement.domain.exception.EmailSenderException;
import com.jcaa.usersmanagement.domain.model.EmailDestinationModel;
import com.jcaa.usersmanagement.domain.model.ExportedReportModel;
import java.nio.file.Path;
import java.time.LocalDateTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@DisplayName("ReportNotificationService")
@ExtendWith(MockitoExtension.class)
class ReportNotificationServiceTest {

  @Mock private EmailSenderPort sender;

  private static final ExportedReportModel REPORT = new ExportedReportModel(
      Path.of("reportes", "consulta_12_20261201_153012.pdf"), ExportFormat.PDF,
      "Consulta 12 - Obtener el numero de votos", 5, LocalDateTime.of(2026, 12, 1, 15, 30, 12));

  @Test
  @DisplayName("el correo lleva consulta, fecha, formato y cantidad de registros")
  void sendsReportData() {
    final ReportNotificationService service =
        new ReportNotificationService(sender, "prueba@correo.com", "Equipo de prueba");

    service.notifyReportGenerated(REPORT);

    final ArgumentCaptor<EmailDestinationModel> captor = ArgumentCaptor.forClass(EmailDestinationModel.class);
    verify(sender).send(captor.capture());
    final EmailDestinationModel mail = captor.getValue();
    assertEquals("prueba@correo.com", mail.getDestinationEmail());
    assertEquals("Reporte generado - Consulta 12 (PDF)", mail.getSubject());
    assertTrue(mail.getBody().contains("Consulta 12 - Obtener el numero de votos"));
    assertTrue(mail.getBody().contains("01/12/2026 15:30:12"));
    assertTrue(mail.getBody().contains(">PDF<"));
    assertTrue(mail.getBody().contains(">5<"));
    assertFalse(mail.getBody().contains("{{"));
    assertFalse(mail.getBody().toLowerCase().contains("password"));
  }

  @Test
  @DisplayName("si el SMTP falla la excepcion llega al llamador")
  void propagatesSmtpFailure() {
    doThrow(EmailSenderException.becauseSmtpFailed("prueba@correo.com", "Connection refused"))
        .when(sender).send(any());
    final ReportNotificationService service =
        new ReportNotificationService(sender, "prueba@correo.com", "Equipo de prueba");

    assertThrows(EmailSenderException.class, () -> service.notifyReportGenerated(REPORT));
  }
}
