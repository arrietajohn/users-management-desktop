package com.jcaa.usersmanagement.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.jcaa.usersmanagement.application.port.out.CeaQueryPort;
import com.jcaa.usersmanagement.application.port.out.ReportExporterStrategy;
import com.jcaa.usersmanagement.domain.exception.EmailSenderException;
import com.jcaa.usersmanagement.domain.model.ConsultaCeaResultado;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class CeaReportServiceTest {

  private static final ConsultaCeaResultado RESULTADO =
      new ConsultaCeaResultado(
          "C1_Obras_Por_Genero",
          Map.of("genero", "Rock"),
          List.of("clave"),
          List.of(Map.of("clave", "OB-001"), Map.of("clave", "OB-002")),
          LocalDateTime.of(2026, 12, 5, 10, 0));

  /** Puerto de consulta falso: guarda el último argumento recibido. */
  private static final class FakeQueryPort implements CeaQueryPort {
    String ultimoGenero;
    int ultimoAnio;
    LocalDate ultimoDesde;

    @Override
    public ConsultaCeaResultado consultarObrasPorGenero(final String genero) {
      ultimoGenero = genero;
      return RESULTADO;
    }

    @Override
    public ConsultaCeaResultado consultarEdicionesPorAnio(final int anio) {
      ultimoAnio = anio;
      return RESULTADO;
    }

    @Override
    public ConsultaCeaResultado consultarPistasPorCd(final String claveCd) {
      return RESULTADO;
    }

    @Override
    public ConsultaCeaResultado consultarResumenPistasPorCd() {
      return RESULTADO;
    }

    @Override
    public ConsultaCeaResultado consultarVentasPorPeriodo(final LocalDate desde, final LocalDate hasta) {
      ultimoDesde = desde;
      return RESULTADO;
    }
  }

  private static ReportExporterStrategy exportadorFalso(final String formato, final String extension) {
    return new ReportExporterStrategy() {
      @Override
      public String formato() {
        return formato;
      }

      @Override
      public String extension() {
        return extension;
      }

      @Override
      public Path exportar(final ConsultaCeaResultado resultado, final Path directorioSalida) {
        return directorioSalida.resolve("reporte." + extension);
      }
    };
  }

  private final FakeQueryPort queryPort = new FakeQueryPort();
  private final List<String> correosEnviados = new ArrayList<>();
  private final CeaReportService service =
      new CeaReportService(
          queryPort,
          List.of(exportadorFalso("JSON", "json"), exportadorFalso("PDF", "pdf")),
          Path.of("reports"),
          new ReportNotificationService(destino -> correosEnviados.add(destino.getBody())));

  @Test
  void shouldTrimGenreAndDelegateToQueryPort() {
    service.consultarObrasPorGenero("  Rock  ");
    assertEquals("Rock", queryPort.ultimoGenero);
  }

  @Test
  void shouldRejectBlankGenre() {
    assertThrows(IllegalArgumentException.class, () -> service.consultarObrasPorGenero("   "));
  }

  @Test
  void shouldRejectYearOutOfRange() {
    assertThrows(IllegalArgumentException.class, () -> service.consultarEdicionesPorAnio(1500));
    assertThrows(IllegalArgumentException.class, () -> service.consultarEdicionesPorAnio(3000));
  }

  @Test
  void shouldAcceptValidYear() {
    service.consultarEdicionesPorAnio(1995);
    assertEquals(1995, queryPort.ultimoAnio);
  }

  @Test
  void shouldRejectInvertedDateRange() {
    assertThrows(
        IllegalArgumentException.class,
        () -> service.consultarVentasPorPeriodo(LocalDate.of(2025, 5, 1), LocalDate.of(2025, 1, 1)));
  }

  @Test
  void shouldRejectNullDates() {
    assertThrows(IllegalArgumentException.class, () -> service.consultarVentasPorPeriodo(null, null));
  }

  @Test
  void shouldChooseExporterByFormatIgnoringCase() {
    assertEquals(Path.of("reports", "reporte.json"), service.exportar(RESULTADO, "json"));
    assertEquals(Path.of("reports", "reporte.pdf"), service.exportar(RESULTADO, "PDF"));
  }

  @Test
  void shouldRejectUnknownFormat() {
    assertThrows(IllegalArgumentException.class, () -> service.exportar(RESULTADO, "XML"));
  }

  @Test
  void shouldListRegisteredFormats() {
    assertEquals(List.of("JSON", "PDF"), service.formatosDisponibles());
  }

  @Test
  void shouldSendNotificationWithQueryNameAndRecordCount() {
    service.notificarReporte(RESULTADO, "json", "prueba@ejemplo.com");
    assertEquals(1, correosEnviados.size());
    assertTrue(correosEnviados.get(0).contains("C1_Obras_Por_Genero"));
    assertTrue(correosEnviados.get(0).contains("JSON"));
  }

  @Test
  void shouldPropagateSmtpFailure() {
    final CeaReportService conFallo =
        new CeaReportService(
            queryPort,
            List.of(exportadorFalso("JSON", "json")),
            Path.of("reports"),
            new ReportNotificationService(
                destino -> {
                  throw EmailSenderException.becauseSmtpFailed(destino.getDestinationEmail(), "535");
                }));
    assertThrows(
        EmailSenderException.class,
        () -> conFallo.notificarReporte(RESULTADO, "JSON", "prueba@ejemplo.com"));
  }
}
