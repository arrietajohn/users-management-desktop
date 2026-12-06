package com.jcaa.usersmanagement.application.port.out;

import com.jcaa.usersmanagement.domain.model.ConsultaCeaResultado;
import java.nio.file.Path;

/**
 * Contrato común del patrón Strategy para exportar el resultado de una consulta. Cada formato
 * (JSON, Excel, PDF) tiene su propia implementación.
 */
public interface ReportExporterStrategy {

  /** Nombre del formato en mayúsculas, p. ej. "JSON", "EXCEL", "PDF". */
  String formato();

  /** Extensión del archivo generado sin punto, p. ej. "json", "xlsx", "pdf". */
  String extension();

  /**
   * Transforma el resultado en un archivo dentro de {@code directorioSalida}.
   *
   * @return la ruta del archivo creado
   * @throws com.jcaa.usersmanagement.domain.exception.ReportExportException si no se puede escribir
   */
  Path exportar(ConsultaCeaResultado resultado, Path directorioSalida);
}
