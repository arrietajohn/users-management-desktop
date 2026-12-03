package com.jcaa.usersmanagement.domain.model;

import static org.junit.jupiter.api.Assertions.*;

import com.jcaa.usersmanagement.domain.enums.CeaQuery;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("QueryReport")
class QueryReportTest {

  private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 3, 10, 30);
  private static final List<String> COLUMNS = List.of("Codigo", "Nombre");

  @Test
  @DisplayName("exposes title, row count and filters in the given order")
  void shouldExposeReportData() {
    final Map<String, String> filters = new LinkedHashMap<>();
    filters.put("Edad minima", "18");
    filters.put("Edad maxima", "30");

    final QueryReport report =
        new QueryReport(
            CeaQuery.CANDIDATES_BY_AGE_AND_GENDER,
            filters,
            NOW,
            COLUMNS,
            List.of(List.of("CAN101", "Mariana"), List.of("CAN105", "Valentina")));

    assertEquals(CeaQuery.CANDIDATES_BY_AGE_AND_GENDER.getTitle(), report.getTitle());
    assertEquals(2, report.getRowCount());
    assertFalse(report.isEmpty());
    assertEquals(List.of("Edad minima", "Edad maxima"), List.copyOf(report.getFilters().keySet()));
  }

  @Test
  @DisplayName("an empty result is valid and reports zero rows")
  void shouldAllowEmptyRows() {
    final QueryReport report =
        new QueryReport(CeaQuery.CASTINGS_BY_CLIENT, Map.of(), NOW, COLUMNS, List.of());

    assertTrue(report.isEmpty());
    assertEquals(0, report.getRowCount());
  }

  @Test
  @DisplayName("null cells are stored as empty strings")
  void shouldReplaceNullCellsWithEmptyStrings() {
    final QueryReport report =
        new QueryReport(
            CeaQuery.CASTINGS_BY_CLIENT,
            Map.of(),
            NOW,
            COLUMNS,
            List.of(Arrays.asList("LAB07", null)));

    assertEquals(List.of("LAB07", ""), report.getRows().get(0));
  }

  @Test
  @DisplayName("rows and columns are defensive copies")
  void shouldCopyRowsAndColumns() {
    final List<String> columns = new ArrayList<>(COLUMNS);
    final List<List<String>> rows = new ArrayList<>();
    rows.add(List.of("CAS101", "Coleccion"));

    final QueryReport report =
        new QueryReport(CeaQuery.PRESENTIAL_CASTINGS_WITH_TESTS, Map.of(), NOW, columns, rows);
    columns.add("Extra");
    rows.clear();

    assertEquals(2, report.getColumns().size());
    assertEquals(1, report.getRowCount());
    assertThrows(UnsupportedOperationException.class, () -> report.getRows().clear());
  }

  @Test
  @DisplayName("rejects a row whose size does not match the columns")
  void shouldRejectRowWithWrongSize() {
    final List<List<String>> rows = List.of(List.of("solo una"));

    assertThrows(
        IllegalArgumentException.class,
        () -> new QueryReport(CeaQuery.CLIENT_PROFITABILITY, Map.of(), NOW, COLUMNS, rows));
  }

  @Test
  @DisplayName("rejects empty columns and null arguments")
  void shouldRejectInvalidArguments() {
    final List<String> noColumns = List.of();
    final List<List<String>> noRows = List.of();

    assertThrows(
        IllegalArgumentException.class,
        () -> new QueryReport(CeaQuery.CLIENT_PROFITABILITY, Map.of(), NOW, noColumns, noRows));
    assertThrows(
        NullPointerException.class,
        () -> new QueryReport(null, Map.of(), NOW, COLUMNS, noRows));
    assertThrows(
        NullPointerException.class,
        () -> new QueryReport(CeaQuery.CLIENT_PROFITABILITY, Map.of(), null, COLUMNS, noRows));
  }

  @Test
  @DisplayName("every CEA query has a number from 1 to 5 and a title")
  void shouldDefineFiveNumberedQueries() {
    final CeaQuery[] queries = CeaQuery.values();

    assertEquals(5, queries.length);
    for (int index = 0; index < queries.length; index++) {
      assertEquals(index + 1, queries[index].getNumber());
      assertFalse(queries[index].getTitle().isBlank());
    }
  }
}
