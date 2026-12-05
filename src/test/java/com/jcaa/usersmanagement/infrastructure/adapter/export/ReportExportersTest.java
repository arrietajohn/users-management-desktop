package com.jcaa.usersmanagement.infrastructure.adapter.export;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jcaa.usersmanagement.domain.enums.ExportFormat;
import com.jcaa.usersmanagement.domain.model.QueryResultModel;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

@DisplayName("Exportadores JSON, Excel y PDF")
class ReportExportersTest {

  private static final QueryResultModel RESULT = new QueryResultModel(
      "Consulta 12 - Votos por candidato",
      "Comuna: Concepción",
      List.of("Candidato", "Partido", "Votos"),
      List.of(List.of("Carolina Paz Fuentes Morales", "FSP", "377"),
              List.of("Rodrigo Andrés Valenzuela Soto", "PRC", "340")),
      LocalDateTime.of(2026, 12, 1, 15, 30, 12));

  @Test
  @DisplayName("JSON: metadatos y registros con numeros como numeros")
  void json(@TempDir final Path dir) throws Exception {
    final Path file = new JsonReportExporter().export(RESULT, dir);

    final JsonNode root = new ObjectMapper().readTree(file.toFile());
    assertTrue(file.getFileName().toString().endsWith("20261201_153012.json"));
    assertEquals(2, root.get("cantidadRegistros").asInt());
    assertEquals("Comuna: Concepción", root.get("filtro").asText());
    assertEquals(377, root.get("registros").get(0).get("Votos").asInt());
    assertTrue(root.get("registros").get(0).get("Votos").isNumber());
  }

  @Test
  @DisplayName("Excel: encabezado en la fila 5 y datos debajo")
  void excel(@TempDir final Path dir) throws Exception {
    final Path file = new ExcelReportExporter().export(RESULT, dir);

    try (InputStream in = Files.newInputStream(file); XSSFWorkbook wb = new XSSFWorkbook(in)) {
      final Sheet sheet = wb.getSheet("Resultado");
      assertEquals("Consulta 12 - Votos por candidato", sheet.getRow(0).getCell(0).getStringCellValue());
      assertEquals("Votos", sheet.getRow(4).getCell(2).getStringCellValue());
      assertEquals(377.0, sheet.getRow(5).getCell(2).getNumericCellValue());
    }
  }

  @Test
  @DisplayName("PDF: se crea un archivo PDF valido")
  void pdf(@TempDir final Path dir) throws Exception {
    final Path file = new PdfReportExporter().export(RESULT, dir);

    final byte[] bytes = Files.readAllBytes(file);
    assertTrue(bytes.length > 500);
    assertEquals("%PDF", new String(bytes, 0, 4));
  }

  @Test
  @DisplayName("cada estrategia declara su formato")
  void formats() {
    assertEquals(ExportFormat.JSON, new JsonReportExporter().format());
    assertEquals(ExportFormat.EXCEL, new ExcelReportExporter().format());
    assertEquals(ExportFormat.PDF, new PdfReportExporter().format());
  }
}
