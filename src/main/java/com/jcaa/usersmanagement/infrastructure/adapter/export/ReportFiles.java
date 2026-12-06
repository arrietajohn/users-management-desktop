package com.jcaa.usersmanagement.infrastructure.adapter.export;

import com.jcaa.usersmanagement.domain.model.ConsultaCeaResultado;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;

/** Utilidades compartidas por los exportadores: nombre de archivo y formato de valores. */
final class ReportFiles {

  private static final DateTimeFormatter MARCA_TIEMPO = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");
  private static final DateTimeFormatter FECHA_LEGIBLE = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

  private ReportFiles() {}

  /** Crea el directorio si hace falta y devuelve {@code <consulta>_<yyyyMMdd_HHmmss>.<ext>}. */
  static Path resolve(final Path directorio, final ConsultaCeaResultado resultado, final String extension)
      throws IOException {
    Files.createDirectories(directorio);
    final String nombre =
        resultado.nombreConsulta() + "_" + resultado.generadoEn().format(MARCA_TIEMPO) + "." + extension;
    return directorio.resolve(nombre);
  }

  static String texto(final Object valor) {
    if (valor == null) {
      return "";
    }
    if (valor instanceof BigDecimal decimal) {
      return decimal.toPlainString();
    }
    return valor.toString();
  }

  static String fecha(final ConsultaCeaResultado resultado) {
    return resultado.generadoEn().format(FECHA_LEGIBLE);
  }

  static String parametros(final ConsultaCeaResultado resultado) {
    if (resultado.parametros().isEmpty()) {
      return "(sin filtros)";
    }
    final StringBuilder sb = new StringBuilder();
    resultado.parametros().forEach((k, v) -> sb.append(sb.length() == 0 ? "" : ", ").append(k).append("=").append(v));
    return sb.toString();
  }
}
