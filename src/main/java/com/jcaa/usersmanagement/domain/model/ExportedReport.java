package com.jcaa.usersmanagement.domain.model;

import com.jcaa.usersmanagement.domain.enums.CeaQuery;
import com.jcaa.usersmanagement.domain.enums.ExportFormat;
import java.time.LocalDateTime;
import java.util.Objects;
import lombok.Value;

/**
 * Resultado de una exportacion: que consulta, en que formato, donde quedo el archivo, cuantos
 * registros tiene y cuando se genero. Con estos datos se arma la notificacion por correo.
 */
@Value
public class ExportedReport {

  CeaQuery query;
  ExportFormat format;
  String fileLocation;
  int recordCount;
  LocalDateTime exportedAt;

  public ExportedReport(
      final CeaQuery query,
      final ExportFormat format,
      final String fileLocation,
      final int recordCount,
      final LocalDateTime exportedAt) {
    this.query = Objects.requireNonNull(query, "query must not be null");
    this.format = Objects.requireNonNull(format, "format must not be null");
    this.fileLocation = Objects.requireNonNull(fileLocation, "fileLocation must not be null");
    if (recordCount < 0) {
      throw new IllegalArgumentException("recordCount must not be negative");
    }
    this.recordCount = recordCount;
    this.exportedAt = Objects.requireNonNull(exportedAt, "exportedAt must not be null");
  }
}
