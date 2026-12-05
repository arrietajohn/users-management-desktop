package com.jcaa.usersmanagement.infrastructure.adapter.export;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.jcaa.usersmanagement.application.port.out.ReportExporterPort;
import com.jcaa.usersmanagement.domain.enums.ExportFormat;
import com.jcaa.usersmanagement.domain.exception.ReportExportException;
import com.jcaa.usersmanagement.domain.model.QueryResultModel;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

/** Estrategia JSON: un objeto con los datos de la consulta y un arreglo de registros. */
public final class JsonReportExporter implements ReportExporterPort {

  private final ObjectMapper mapper = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);

  @Override
  public ExportFormat format() {
    return ExportFormat.JSON;
  }

  @Override
  public Path export(final QueryResultModel result, final Path outputDirectory) {
    final Path file = ReportFiles.target(result, outputDirectory, format());
    final ObjectNode root = mapper.createObjectNode();
    root.put("consulta", result.getQueryName());
    root.put("filtro", result.getFilter());
    root.put("fechaEjecucion", ReportFiles.DISPLAY.format(result.getExecutedAt()));
    root.put("cantidadRegistros", result.rowCount());
    final ArrayNode records = root.putArray("registros");
    final List<String> columns = result.getColumns();
    for (final List<String> row : result.getRows()) {
      final ObjectNode record = records.addObject();
      for (int i = 0; i < columns.size(); i++) {
        putValue(record, columns.get(i), row.get(i));
      }
    }
    try {
      mapper.writeValue(file.toFile(), root);
    } catch (final IOException exception) {
      throw ReportExportException.becauseWriteFailed(format().getLabel(), exception);
    }
    return file;
  }

  /** Los numeros se guardan como numeros y el resto como texto. */
  private static void putValue(final ObjectNode record, final String column, final String value) {
    if (value.matches("-?\\d+")) {
      record.put(column, Long.parseLong(value));
    } else if (value.matches("-?\\d+\\.\\d+")) {
      record.put(column, new java.math.BigDecimal(value));
    } else {
      record.put(column, value);
    }
  }
}
