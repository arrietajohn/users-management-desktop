package com.jcaa.usersmanagement.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.jcaa.usersmanagement.application.port.out.ReportExporterPort;
import com.jcaa.usersmanagement.domain.enums.ExportFormat;
import com.jcaa.usersmanagement.domain.exception.ReportExportException;
import com.jcaa.usersmanagement.domain.model.ExportedReportModel;
import com.jcaa.usersmanagement.domain.model.QueryResultModel;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("ExportReportService (contexto del Strategy)")
class ExportReportServiceTest {

  /** Estrategia falsa que solo recuerda que fue usada. */
  private static final class FakeExporter implements ReportExporterPort {
    private final ExportFormat format;
    private final List<String> calls;

    FakeExporter(final ExportFormat format, final List<String> calls) {
      this.format = format;
      this.calls = calls;
    }

    @Override
    public ExportFormat format() {
      return format;
    }

    @Override
    public Path export(final QueryResultModel result, final Path outputDirectory) {
      calls.add(format.name());
      return outputDirectory.resolve("reporte." + format.getExtension());
    }
  }

  private static final QueryResultModel RESULT =
      new QueryResultModel("Consulta 8", "", List.of("Comuna"), List.of(List.of("Concepción"), List.of("Talcahuano")), LocalDateTime.now());

  @Test
  @DisplayName("elige la estrategia segun el formato pedido")
  void choosesStrategyByFormat() {
    final List<String> calls = new ArrayList<>();
    final ExportReportService service = new ExportReportService(
        List.of(new FakeExporter(ExportFormat.JSON, calls), new FakeExporter(ExportFormat.PDF, calls)),
        Path.of("reportes"));

    final ExportedReportModel exported = service.export(RESULT, ExportFormat.PDF);

    assertEquals(List.of("PDF"), calls);
    assertEquals(Path.of("reportes", "reporte.pdf"), exported.getFile());
    assertEquals(2, exported.getRowCount());
    assertEquals("Consulta 8", exported.getQueryName());
    assertEquals(ExportFormat.PDF, exported.getFormat());
  }

  @Test
  @DisplayName("si no hay estrategia para el formato lanza ReportExportException")
  void missingStrategy() {
    final ExportReportService service = new ExportReportService(List.of(), Path.of("reportes"));

    assertThrows(ReportExportException.class, () -> service.export(RESULT, ExportFormat.EXCEL));
  }

  @Test
  @DisplayName("ExportFormat.fromMenuNumber")
  void fromMenuNumber() {
    assertEquals(ExportFormat.EXCEL, ExportFormat.fromMenuNumber(2).orElseThrow());
    assertEquals(true, ExportFormat.fromMenuNumber(7).isEmpty());
  }
}
