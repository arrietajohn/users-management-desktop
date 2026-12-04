package com.jcaa.usersmanagement.infrastructure.adapter.export;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.jcaa.usersmanagement.application.port.out.ReportExporterPort;
import com.jcaa.usersmanagement.domain.enums.ExportFormat;
import com.jcaa.usersmanagement.domain.exception.ReportExportException;
import com.jcaa.usersmanagement.domain.model.QueryReport;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Estrategia JSON: guarda los datos de la consulta, los filtros, la fecha y cada registro como un
 * objeto cuyas claves son los nombres de las columnas.
 */
public final class JsonReportExporter implements ReportExporterPort {

  private static final DateTimeFormatter DATE_FORMAT =
      DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

  private final ObjectMapper mapper =
      new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);

  @Override
  public ExportFormat getFormat() {
    return ExportFormat.JSON;
  }

  @Override
  public byte[] export(final QueryReport report) {
    try {
      return mapper.writeValueAsBytes(toDocument(report));
    } catch (final JsonProcessingException exception) {
      throw ReportExportException.becauseFormatFailed(getFormat().getDisplayName(), exception);
    }
  }

  private static Map<String, Object> toDocument(final QueryReport report) {
    final Map<String, Object> query = new LinkedHashMap<>();
    query.put("numero", report.getQuery().getNumber());
    query.put("titulo", report.getTitle());

    final Map<String, Object> document = new LinkedHashMap<>();
    document.put("consulta", query);
    document.put("filtros", report.getFilters());
    document.put("generado", report.getGeneratedAt().format(DATE_FORMAT));
    document.put("totalRegistros", report.getRowCount());
    document.put("columnas", report.getColumns());
    document.put("registros", toRecords(report));
    return document;
  }

  private static List<Map<String, String>> toRecords(final QueryReport report) {
    final List<Map<String, String>> records = new ArrayList<>();
    for (final List<String> row : report.getRows()) {
      final Map<String, String> record = new LinkedHashMap<>();
      for (int column = 0; column < report.getColumns().size(); column++) {
        record.put(report.getColumns().get(column), row.get(column));
      }
      records.add(record);
    }
    return records;
  }
}
