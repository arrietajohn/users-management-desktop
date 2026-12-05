package com.jcaa.usersmanagement.infrastructure.adapter.export;

import com.jcaa.usersmanagement.domain.enums.ExportFormat;
import com.jcaa.usersmanagement.domain.exception.ReportExportException;
import com.jcaa.usersmanagement.domain.model.QueryResultModel;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.Normalizer;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import lombok.experimental.UtilityClass;

/** Utilidades comunes de los exportadores: nombre del archivo y carpeta de salida. */
@UtilityClass
class ReportFiles {

  private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");
  static final DateTimeFormatter DISPLAY = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

  /** Ejemplo: consulta_12_obtener_el_numero_de_votos_20261201_153012.pdf */
  Path target(final QueryResultModel result, final Path directory, final ExportFormat format) {
    try {
      Files.createDirectories(directory);
    } catch (final IOException exception) {
      throw ReportExportException.becauseWriteFailed(format.getLabel(), exception);
    }
    final String base = slug(result.getQueryName());
    return directory.resolve(base + "_" + STAMP.format(result.getExecutedAt()) + "." + format.getExtension());
  }

  private String slug(final String text) {
    final String plain = Normalizer.normalize(text, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
    final String slug = plain.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "_").replaceAll("^_|_$", "");
    return slug.length() > 60 ? slug.substring(0, 60).replaceAll("_$", "") : slug;
  }
}
