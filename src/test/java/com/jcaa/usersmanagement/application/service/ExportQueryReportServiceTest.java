package com.jcaa.usersmanagement.application.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

import com.jcaa.usersmanagement.application.port.out.ReportExporterPort;
import com.jcaa.usersmanagement.application.port.out.SaveExportFilePort;
import com.jcaa.usersmanagement.domain.enums.CeaQuery;
import com.jcaa.usersmanagement.domain.enums.ExportFormat;
import com.jcaa.usersmanagement.domain.exception.ReportExportException;
import com.jcaa.usersmanagement.domain.model.ExportedReport;
import com.jcaa.usersmanagement.domain.model.QueryReport;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@DisplayName("ExportQueryReportService")
@ExtendWith(MockitoExtension.class)
class ExportQueryReportServiceTest {

  private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 3, 18, 5, 9);
  private static final Clock CLOCK = Clock.fixed(NOW.toInstant(ZoneOffset.UTC), ZoneOffset.UTC);
  private static final QueryReport REPORT =
      new QueryReport(
          CeaQuery.CLIENT_PROFITABILITY,
          Map.of("Codigo del cliente", "CLI106"),
          NOW.minusMinutes(1),
          List.of("Codigo cliente"),
          List.of(List.of("CLI106")));

  @Mock private ReportExporterPort jsonExporter;
  @Mock private ReportExporterPort pdfExporter;
  @Mock private SaveExportFilePort saveExportFilePort;

  private ExportQueryReportService service;

  @BeforeEach
  void setUp() {
    when(jsonExporter.getFormat()).thenReturn(ExportFormat.JSON);
    when(pdfExporter.getFormat()).thenReturn(ExportFormat.PDF);
    service =
        new ExportQueryReportService(
            List.of(jsonExporter, pdfExporter), saveExportFilePort, CLOCK);
  }

  @Test
  @DisplayName("usa la estrategia del formato pedido y guarda el archivo con nombre y fecha")
  void shouldExportWithSelectedStrategy() {
    final byte[] content = {1, 2, 3};
    when(pdfExporter.export(REPORT)).thenReturn(content);
    when(saveExportFilePort.save("consulta3_20261203_180509.pdf", content))
        .thenReturn("exports/consulta3_20261203_180509.pdf");

    final ExportedReport result = service.execute(REPORT, ExportFormat.PDF);

    verify(jsonExporter, never()).export(any());
    assertEquals(CeaQuery.CLIENT_PROFITABILITY, result.getQuery());
    assertEquals(ExportFormat.PDF, result.getFormat());
    assertEquals("exports/consulta3_20261203_180509.pdf", result.getFileLocation());
    assertEquals(1, result.getRecordCount());
    assertEquals(NOW, result.getExportedAt());
  }

  @Test
  @DisplayName("falla si no hay estrategia para el formato pedido")
  void shouldFailWhenFormatHasNoExporter() {
    final ReportExportException exception =
        assertThrows(
            ReportExportException.class, () -> service.execute(REPORT, ExportFormat.EXCEL));

    assertTrue(exception.getMessage().contains("Excel"));
    verify(saveExportFilePort, never()).save(anyString(), any());
  }

  @Test
  @DisplayName("si el exportador falla no se guarda ningun archivo")
  void shouldNotSaveWhenExporterFails() {
    when(jsonExporter.export(REPORT))
        .thenThrow(ReportExportException.becauseFormatFailed("JSON", new RuntimeException("x")));

    assertThrows(ReportExportException.class, () -> service.execute(REPORT, ExportFormat.JSON));
    verify(saveExportFilePort, never()).save(anyString(), any());
  }

  @Test
  @DisplayName("no permite dos estrategias para el mismo formato")
  void shouldRejectDuplicatedExporters() {
    final List<ReportExporterPort> duplicated = List.of(jsonExporter, jsonExporter);

    assertThrows(
        IllegalArgumentException.class,
        () -> new ExportQueryReportService(duplicated, saveExportFilePort, CLOCK));
  }

  @Test
  @DisplayName("ExportFormat se busca por el numero de la opcion")
  void shouldFindFormatByNumber() {
    assertEquals(ExportFormat.EXCEL, ExportFormat.fromNumber(2).orElseThrow());
    assertTrue(ExportFormat.fromNumber(9).isEmpty());
  }
}
