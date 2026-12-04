package com.jcaa.usersmanagement.infrastructure.adapter.export;

import static org.junit.jupiter.api.Assertions.*;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jcaa.usersmanagement.domain.enums.CeaQuery;
import com.jcaa.usersmanagement.domain.enums.ExportFormat;
import com.jcaa.usersmanagement.domain.model.QueryReport;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("JsonReportExporter")
class JsonReportExporterTest {

  private final JsonReportExporter exporter = new JsonReportExporter();

  @Test
  @DisplayName("genera un JSON con consulta, filtros, fecha, total y registros por columna")
  void shouldExportReportAsJson() throws IOException {
    final Map<String, String> filters = new LinkedHashMap<>();
    filters.put("Edad minima", "18");
    filters.put("Sexo", "F");
    final QueryReport report =
        new QueryReport(
            CeaQuery.CANDIDATES_BY_AGE_AND_GENDER,
            filters,
            LocalDateTime.of(2026, 12, 3, 18, 5, 9),
            List.of("Codigo candidato", "Nombre"),
            List.of(List.of("CAN105", "Valentina Rojas"), List.of("CAN101", "Mariana Zuluaga")));

    final JsonNode json = new ObjectMapper().readTree(exporter.export(report));

    assertEquals(ExportFormat.JSON, exporter.getFormat());
    assertEquals(2, json.get("consulta").get("numero").asInt());
    assertEquals(CeaQuery.CANDIDATES_BY_AGE_AND_GENDER.getTitle(), json.get("consulta").get("titulo").asText());
    assertEquals("F", json.get("filtros").get("Sexo").asText());
    assertEquals("2026-12-03 18:05:09", json.get("generado").asText());
    assertEquals(2, json.get("totalRegistros").asInt());
    assertEquals("Nombre", json.get("columnas").get(1).asText());
    assertEquals("Mariana Zuluaga", json.get("registros").get(1).get("Nombre").asText());
  }

  @Test
  @DisplayName("un reporte sin filas genera una lista de registros vacia")
  void shouldExportEmptyReport() throws IOException {
    final QueryReport report =
        new QueryReport(
            CeaQuery.CANDIDATE_PERFORMANCE, Map.of(), LocalDateTime.now(), List.of("A"), List.of());

    final JsonNode json = new ObjectMapper().readTree(exporter.export(report));

    assertEquals(0, json.get("totalRegistros").asInt());
    assertTrue(json.get("registros").isEmpty());
  }
}
