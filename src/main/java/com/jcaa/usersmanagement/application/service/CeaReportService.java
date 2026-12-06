package com.jcaa.usersmanagement.application.service;

import com.jcaa.usersmanagement.application.port.in.CeaReportUseCase;
import com.jcaa.usersmanagement.application.port.out.CeaQueryPort;
import com.jcaa.usersmanagement.application.port.out.ReportExporterStrategy;
import com.jcaa.usersmanagement.domain.model.ConsultaCeaResultado;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

/**
 * Caso de uso del CEA: valida las entradas, delega la consulta al puerto de salida y elige la
 * estrategia de exportación según el formato (contexto del patrón Strategy).
 */
public final class CeaReportService implements CeaReportUseCase {

  private static final int ANIO_MINIMO = 1900;
  private static final int ANIO_MAXIMO = 2100;

  private final CeaQueryPort queryPort;
  private final Map<String, ReportExporterStrategy> exportadores = new LinkedHashMap<>();
  private final Path directorioSalida;
  private final ReportNotificationService notificationService;

  public CeaReportService(
      final CeaQueryPort queryPort,
      final Collection<ReportExporterStrategy> exportadores,
      final Path directorioSalida,
      final ReportNotificationService notificationService) {
    this.queryPort = Objects.requireNonNull(queryPort);
    this.directorioSalida = Objects.requireNonNull(directorioSalida);
    this.notificationService = Objects.requireNonNull(notificationService);
    for (final ReportExporterStrategy exportador : exportadores) {
      this.exportadores.put(normalizar(exportador.formato()), exportador);
    }
  }

  @Override
  public ConsultaCeaResultado consultarObrasPorGenero(final String genero) {
    return queryPort.consultarObrasPorGenero(exigirTexto(genero, "El género"));
  }

  @Override
  public ConsultaCeaResultado consultarEdicionesPorAnio(final int anio) {
    if (anio < ANIO_MINIMO || anio > ANIO_MAXIMO) {
      throw new IllegalArgumentException(
          "El año debe estar entre " + ANIO_MINIMO + " y " + ANIO_MAXIMO + ".");
    }
    return queryPort.consultarEdicionesPorAnio(anio);
  }

  @Override
  public ConsultaCeaResultado consultarPistasPorCd(final String claveCd) {
    return queryPort.consultarPistasPorCd(exigirTexto(claveCd, "La clave del CD"));
  }

  @Override
  public ConsultaCeaResultado consultarResumenPistasPorCd() {
    return queryPort.consultarResumenPistasPorCd();
  }

  @Override
  public ConsultaCeaResultado consultarVentasPorPeriodo(
      final LocalDate desde, final LocalDate hasta) {
    if (desde == null || hasta == null) {
      throw new IllegalArgumentException("Las fechas 'desde' y 'hasta' son requeridas.");
    }
    if (desde.isAfter(hasta)) {
      throw new IllegalArgumentException("La fecha 'desde' no puede ser posterior a 'hasta'.");
    }
    return queryPort.consultarVentasPorPeriodo(desde, hasta);
  }

  @Override
  public List<String> formatosDisponibles() {
    return List.copyOf(exportadores.keySet());
  }

  @Override
  public Path exportar(final ConsultaCeaResultado resultado, final String formato) {
    Objects.requireNonNull(resultado, "El resultado a exportar es requerido.");
    return estrategia(formato).exportar(resultado, directorioSalida);
  }

  @Override
  public void notificarReporte(
      final ConsultaCeaResultado resultado, final String formato, final String correoDestino) {
    Objects.requireNonNull(resultado, "El resultado del reporte es requerido.");
    final ReportExporterStrategy exportador = estrategia(formato);
    notificationService.notificar(resultado, exportador.formato(), correoDestino);
  }

  private ReportExporterStrategy estrategia(final String formato) {
    final ReportExporterStrategy exportador = exportadores.get(normalizar(formato));
    if (exportador == null) {
      throw new IllegalArgumentException(
          "Formato no soportado: '" + formato + "'. Disponibles: " + exportadores.keySet());
    }
    return exportador;
  }

  private static String normalizar(final String formato) {
    return formato == null ? "" : formato.trim().toUpperCase(Locale.ROOT);
  }

  private static String exigirTexto(final String valor, final String campo) {
    if (valor == null || valor.isBlank()) {
      throw new IllegalArgumentException(campo + " es requerido.");
    }
    return valor.trim();
  }
}
