package com.jcaa.usersmanagement.domain.model;

import com.jcaa.usersmanagement.domain.enums.ExportFormat;
import java.nio.file.Path;
import java.time.LocalDateTime;
import lombok.Value;

/** Datos del archivo generado: se muestran en consola y se envian en la notificacion. */
@Value
public class ExportedReportModel {
  Path file;
  ExportFormat format;
  String queryName;
  int rowCount;
  LocalDateTime generatedAt;
}
