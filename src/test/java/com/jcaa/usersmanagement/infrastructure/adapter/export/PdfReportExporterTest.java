package com.jcaa.usersmanagement.infrastructure.adapter.export;

import static org.junit.jupiter.api.Assertions.*;

import com.jcaa.usersmanagement.domain.enums.CeaQuery;
import com.jcaa.usersmanagement.domain.enums.ExportFormat;
import com.jcaa.usersmanagement.domain.model.QueryReport;
import com.lowagie.text.pdf.PdfReader;
import com.lowagie.text.pdf.parser.PdfTextExtractor;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("PdfReportExporter")
class PdfReportExporterTest {

  private final PdfReportExporter exporter = new PdfReportExporter();

  private static String extractText(final byte[] pdf) throws IOException {
    final PdfReader reader = new PdfReader(pdf);
    try {
      return new PdfTextExtractor(reader).getTextFromPage(1);
    } finally {
      reader.close();
    }
  }

  @Test
  @DisplayName("genera un PDF con titulo, filtros, total y la tabla de registros")
  void shouldExportReportAsPdf() throws IOException {
    final QueryReport report =
        new QueryReport(
            CeaQuery.PRESENTIAL_CASTINGS_WITH_TESTS,
            Map.of("Minimo de pruebas", "1"),
            LocalDateTime.of(2026, 12, 3, 18, 5, 9),
            List.of("Codigo casting", "Pruebas"),
            List.of(List.of("CAS101", "3"), List.of("CAS102", "2")));

    final byte[] pdf = exporter.export(report);
    final String text = extractText(pdf);

    assertEquals(ExportFormat.PDF, exporter.getFormat());
    assertEquals("%PDF", new String(pdf, 0, 4));
    assertTrue(text.contains("Consulta 5"));
    assertTrue(text.contains("Minimo de pruebas: 1"));
    assertTrue(text.contains("Total registros: 2"));
    assertTrue(text.contains("CAS102"));
  }

  @Test
  @DisplayName("un reporte vacio genera un PDF con el mensaje de sin registros")
  void shouldExportEmptyReport() throws IOException {
    final QueryReport report =
        new QueryReport(
            CeaQuery.CANDIDATE_PERFORMANCE, Map.of(), LocalDateTime.now(), List.of("A"), List.of());

    assertTrue(extractText(exporter.export(report)).contains("No se encontraron registros"));
  }
}
