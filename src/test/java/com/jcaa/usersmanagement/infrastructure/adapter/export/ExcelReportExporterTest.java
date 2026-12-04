package com.jcaa.usersmanagement.infrastructure.adapter.export;

import static org.junit.jupiter.api.Assertions.*;

import com.jcaa.usersmanagement.domain.enums.CeaQuery;
import com.jcaa.usersmanagement.domain.enums.ExportFormat;
import com.jcaa.usersmanagement.domain.model.QueryReport;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("ExcelReportExporter")
class ExcelReportExporterTest {

  private final ExcelReportExporter exporter = new ExcelReportExporter();

  @Test
  @DisplayName("genera un .xlsx con titulo, filtros, fecha, total, encabezado y filas")
  void shouldExportReportAsExcel() throws IOException {
    final QueryReport report =
        new QueryReport(
            CeaQuery.CASTINGS_BY_CLIENT,
            Map.of("Codigo del cliente", "CLI101"),
            LocalDateTime.of(2026, 12, 3, 18, 5, 9),
            List.of("Codigo casting", "Costo"),
            List.of(List.of("LAB07", "2200000.00"), List.of("LAB09", "2000000.00")));

    try (Workbook workbook = new XSSFWorkbook(new ByteArrayInputStream(exporter.export(report)))) {
      final Sheet sheet = workbook.getSheet("Resultado");

      assertEquals(ExportFormat.EXCEL, exporter.getFormat());
      assertEquals(
          "Consulta 1: " + CeaQuery.CASTINGS_BY_CLIENT.getTitle(),
          sheet.getRow(0).getCell(0).getStringCellValue());
      assertEquals("CLI101", sheet.getRow(1).getCell(1).getStringCellValue());
      assertEquals("2026-12-03 18:05:09", sheet.getRow(2).getCell(1).getStringCellValue());
      assertEquals("2", sheet.getRow(3).getCell(1).getStringCellValue());
      assertEquals("Codigo casting", sheet.getRow(5).getCell(0).getStringCellValue());
      assertEquals("LAB09", sheet.getRow(7).getCell(0).getStringCellValue());
      assertEquals("2000000.00", sheet.getRow(7).getCell(1).getStringCellValue());
    }
  }
}
