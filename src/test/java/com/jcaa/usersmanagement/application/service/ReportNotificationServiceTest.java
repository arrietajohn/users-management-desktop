package com.jcaa.usersmanagement.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.jcaa.usersmanagement.domain.model.ConsultaCeaResultado;
import com.jcaa.usersmanagement.domain.model.EmailDestinationModel;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class ReportNotificationServiceTest {

  private final List<EmailDestinationModel> enviados = new ArrayList<>();
  private final ReportNotificationService service = new ReportNotificationService(enviados::add);

  private static ConsultaCeaResultado resultado(final String nombre) {
    return new ConsultaCeaResultado(
        nombre,
        Map.of(),
        List.of("a"),
        List.of(Map.of("a", 1), Map.of("a", 2), Map.of("a", 3)),
        LocalDateTime.of(2026, 12, 5, 10, 30, 15));
  }

  @Test
  void shouldIncludeQueryDateFormatAndRecordCount() {
    service.notificar(resultado("C4_Resumen_Pistas_Por_CD"), "EXCEL", "prueba@ejemplo.com");

    final EmailDestinationModel correo = enviados.get(0);
    assertEquals("prueba@ejemplo.com", correo.getDestinationEmail());
    assertTrue(correo.getSubject().contains("C4_Resumen_Pistas_Por_CD"));
    assertTrue(correo.getBody().contains("2026-12-05 10:30:15"));
    assertTrue(correo.getBody().contains("EXCEL"));
    assertTrue(correo.getBody().contains(">3<"));
  }

  @Test
  void shouldNeverMentionPasswords() {
    service.notificar(resultado("C1_Obras_Por_Genero"), "JSON", "prueba@ejemplo.com");
    assertFalse(enviados.get(0).getBody().toLowerCase().contains("password"));
  }

  @Test
  void shouldEscapeHtmlInValues() {
    service.notificar(resultado("<script>x</script>"), "JSON", "prueba@ejemplo.com");
    assertFalse(enviados.get(0).getBody().contains("<script>"));
  }

  @Test
  void shouldRejectInvalidRecipient() {
    assertThrows(
        IllegalArgumentException.class,
        () -> service.notificar(resultado("C1"), "JSON", "no-es-un-correo"));
    assertThrows(
        IllegalArgumentException.class, () -> service.notificar(resultado("C1"), "JSON", null));
  }
}
