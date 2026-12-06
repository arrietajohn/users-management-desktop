package com.jcaa.usersmanagement.infrastructure.adapter.export;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.jcaa.usersmanagement.application.port.out.ReportExporterStrategy;
import com.jcaa.usersmanagement.domain.model.ConsultaCeaResultado;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ReportExportersTest {

  @TempDir Path tempDir;

  private static ConsultaCeaResultado resultado() {
    final Map<String, Object> fila = new LinkedHashMap<>();
    fila.put("clave", "OB-001");
    fila.put("nombre", "Canción Animal");
    fila.put("precio", new BigDecimal("45000.00"));
    fila.put("nota", null);
    return new ConsultaCeaResultado(
        "C1_Obras_Por_Genero",
        Map.of("genero", "Rock"),
        List.of("clave", "nombre", "precio", "nota"),
        List.of(fila),
        LocalDateTime.of(2026, 12, 5, 10, 0, 0));
  }

  @Test
  void jsonExporterShouldWriteReadableUtf8File() throws IOException {
    final ReportExporterStrategy exporter = new JsonReportExporter();

    final Path archivo = exporter.exportar(resultado(), tempDir);

    assertEquals("C1_Obras_Por_Genero_20261205_100000.json", archivo.getFileName().toString());
    final String contenido = Files.readString(archivo, StandardCharsets.UTF_8);
    assertTrue(contenido.contains("\"consulta\": \"C1_Obras_Por_Genero\""));
    assertTrue(contenido.contains("Canción Animal"));
    assertTrue(contenido.contains("\"totalRegistros\": 1"));
    assertTrue(contenido.contains("\"nota\": null"));
  }

  @Test
  void excelExporterShouldWriteHeaderAndNumericCells() throws IOException {
    final ReportExporterStrategy exporter = new ExcelReportExporter();

    final Path archivo = exporter.exportar(resultado(), tempDir);

    assertEquals("xlsx", exporter.extension());
    try (InputStream in = Files.newInputStream(archivo);
        XSSFWorkbook libro = new XSSFWorkbook(in)) {
      final Sheet hoja = libro.getSheet("Resultado");
      assertEquals("clave", hoja.getRow(0).getCell(0).getStringCellValue());
      assertEquals("OB-001", hoja.getRow(1).getCell(0).getStringCellValue());
      assertEquals(45000.0, hoja.getRow(1).getCell(2).getNumericCellValue(), 0.001);
      assertEquals("C1_Obras_Por_Genero", libro.getSheet("Metadatos").getRow(0).getCell(1).getStringCellValue());
    }
  }

  @Test
  void pdfExporterShouldWriteValidPdfFile() throws IOException {
    final ReportExporterStrategy exporter = new PdfReportExporter();

    final Path archivo = exporter.exportar(resultado(), tempDir);

    final byte[] bytes = Files.readAllBytes(archivo);
    assertTrue(bytes.length > 500);
    assertEquals("%PDF", new String(bytes, 0, 4, StandardCharsets.US_ASCII));
  }

  @Test
  void shouldCreateOutputDirectoryWhenMissing() {
    final Path nuevo = tempDir.resolve("carpeta/nueva");
    final Path archivo = new JsonReportExporter().exportar(resultado(), nuevo);
    assertTrue(Files.exists(archivo));
  }
}
