package com.jcaa.usersmanagement.infrastructure.adapter.export;

import com.jcaa.usersmanagement.application.port.out.report.ReportExporterPort;
import com.jcaa.usersmanagement.application.service.dto.report.ReportColumn;
import com.jcaa.usersmanagement.application.service.dto.report.ReportExportRequest;
import com.jcaa.usersmanagement.application.service.dto.report.ReportExportResponse;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

public final class XlsxReportExporterAdapter implements ReportExporterPort {
  @Override public String format() { return "xlsx"; }

  @Override
  public ReportExportResponse export(final ReportExportRequest request) {
    try (XSSFWorkbook workbook = new XSSFWorkbook()) {
      final Sheet sheet = workbook.createSheet("Report");
      final List<ReportColumn> cols = request.report().columns();
      final CellStyle headerStyle = workbook.createCellStyle();
      final Font font = workbook.createFont();
      font.setBold(true);
      headerStyle.setFont(font);

      final Row header = sheet.createRow(0);
      for (int i = 0; i < cols.size(); i++) {
        final Cell cell = header.createCell(i);
        cell.setCellValue(cols.get(i).label());
        cell.setCellStyle(headerStyle);
      }
      int r = 1;
      for (final Map<String, Object> rowData : request.report().rows()) {
        final Row row = sheet.createRow(r++);
        for (int c = 0; c < cols.size(); c++) {
          final Object value = rowData.get(cols.get(c).key());
          row.createCell(c).setCellValue(value == null ? "" : String.valueOf(value));
        }
      }
      for (int i = 0; i < cols.size(); i++) sheet.autoSizeColumn(i);

      final Path out = Path.of(request.outputPath());
      if (out.getParent() != null) Files.createDirectories(out.getParent());
      try (OutputStream os = Files.newOutputStream(out)) { workbook.write(os); }
      return new ReportExportResponse(format(), out.toAbsolutePath().toString(), request.report().totalRecords());
    } catch (final IOException e) {
      throw new IllegalStateException("Failed to export XLSX report", e);
    }
  }
}
