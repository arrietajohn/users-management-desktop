package com.jcaa.usersmanagement.domain.model;

import com.jcaa.usersmanagement.domain.enums.CeaQuery;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import lombok.Value;

/**
 * Resultado tabular de una consulta del CEA: que consulta se ejecuto, con que filtros, cuando, y
 * sus columnas y filas. Es el contrato comun que reciben los exportadores (JSON, Excel y PDF) y la
 * notificacion por correo.
 */
@Value
public class QueryReport {

  CeaQuery query;
  Map<String, String> filters;
  LocalDateTime generatedAt;
  List<String> columns;
  List<List<String>> rows;

  public QueryReport(
      final CeaQuery query,
      final Map<String, String> filters,
      final LocalDateTime generatedAt,
      final List<String> columns,
      final List<List<String>> rows) {
    this.query = Objects.requireNonNull(query, "query must not be null");
    // LinkedHashMap conserva el orden en que se ingresaron los filtros.
    this.filters =
        Collections.unmodifiableMap(
            new LinkedHashMap<>(Objects.requireNonNull(filters, "filters must not be null")));
    this.generatedAt = Objects.requireNonNull(generatedAt, "generatedAt must not be null");
    this.columns = List.copyOf(Objects.requireNonNull(columns, "columns must not be null"));
    if (this.columns.isEmpty()) {
      throw new IllegalArgumentException("columns must not be empty");
    }
    Objects.requireNonNull(rows, "rows must not be null");
    for (final List<String> row : rows) {
      if (row.size() != this.columns.size()) {
        throw new IllegalArgumentException(
            "each row must have " + this.columns.size() + " values but had " + row.size());
      }
    }
    this.rows = rows.stream().map(QueryReport::copyRow).toList();
  }

  private static List<String> copyRow(final List<String> row) {
    // List.copyOf no admite null; las celdas vacias se guardan como cadena vacia.
    return row.stream().map(value -> value == null ? "" : value).toList();
  }

  public String getTitle() {
    return query.getTitle();
  }

  public int getRowCount() {
    return rows.size();
  }

  public boolean isEmpty() {
    return rows.isEmpty();
  }
}
