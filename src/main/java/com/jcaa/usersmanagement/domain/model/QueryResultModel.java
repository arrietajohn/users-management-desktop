package com.jcaa.usersmanagement.domain.model;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import lombok.Value;

/**
 * Resultado tabular de una consulta del CEA: nombre de la consulta, filtro usado, columnas y filas.
 * Es lo que reciben los exportadores (JSON, Excel, PDF) y la notificacion por correo.
 */
@Value
public class QueryResultModel {

  String queryName;
  String filter;
  List<String> columns;
  List<List<String>> rows;
  LocalDateTime executedAt;

  public QueryResultModel(
      final String queryName,
      final String filter,
      final List<String> columns,
      final List<List<String>> rows,
      final LocalDateTime executedAt) {
    this.queryName = Objects.requireNonNull(queryName, "El nombre de la consulta es requerido.");
    this.filter = filter;
    this.columns = List.copyOf(Objects.requireNonNull(columns, "Las columnas son requeridas."));
    this.rows = Objects.requireNonNull(rows, "Las filas son requeridas.").stream()
        .map(row -> row.stream().map(v -> v == null ? "" : v).toList())
        .toList();
    this.executedAt = Objects.requireNonNull(executedAt, "La fecha de ejecucion es requerida.");
  }

  public int rowCount() {
    return rows.size();
  }
}
