package com.jcaa.usersmanagement.infrastructure.adapter.export;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.jcaa.usersmanagement.application.port.out.ReportExporterStrategy;
import com.jcaa.usersmanagement.domain.exception.ReportExportException;
import com.jcaa.usersmanagement.domain.model.ConsultaCeaResultado;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Estrategia de exportación a JSON (Gson). */
public final class JsonReportExporter implements ReportExporterStrategy {

  private static final Gson GSON =
      new GsonBuilder().setPrettyPrinting().serializeNulls().disableHtmlEscaping().create();

  @Override
  public String formato() {
    return "JSON";
  }

  @Override
  public String extension() {
    return "json";
  }

  @Override
  public Path exportar(final ConsultaCeaResultado resultado, final Path directorioSalida) {
    try {
      final Path archivo = ReportFiles.resolve(directorioSalida, resultado, extension());
      Files.writeString(archivo, GSON.toJson(construirDocumento(resultado)), StandardCharsets.UTF_8);
      return archivo;
    } catch (final IOException | RuntimeException exception) {
      throw ReportExportException.becauseExportFailed(formato(), exception);
    }
  }

  private static Map<String, Object> construirDocumento(final ConsultaCeaResultado resultado) {
    final Map<String, Object> documento = new LinkedHashMap<>();
    documento.put("consulta", resultado.nombreConsulta());
    documento.put("generadoEn", ReportFiles.fecha(resultado));
    documento.put("parametros", resultado.parametros());
    documento.put("totalRegistros", resultado.cantidadRegistros());
    documento.put("columnas", resultado.columnas());
    documento.put("registros", resultado.filas());
    return documento;
  }
}
