package com.jcaa.usersmanagement.application.port.out;

import com.jcaa.usersmanagement.domain.enums.ExportFormat;
import com.jcaa.usersmanagement.domain.model.QueryResultModel;
import java.nio.file.Path;

/**
 * Contrato comun del patron Strategy: cada formato (JSON, Excel, PDF) tiene su propia
 * implementacion en la capa de infraestructura y todas se usan igual.
 */
public interface ReportExporterPort {

  /** Formato que sabe generar esta estrategia. */
  ExportFormat format();

  /** Escribe el resultado en un archivo dentro de la carpeta indicada y devuelve su ruta. */
  Path export(QueryResultModel result, Path outputDirectory);
}
