package com.jcaa.usersmanagement.infrastructure.adapter.export;

import com.jcaa.usersmanagement.application.port.out.ReportExporterPort;
import com.jcaa.usersmanagement.domain.enums.ExportFormat;
import com.jcaa.usersmanagement.domain.exception.ReportExportException;
import com.jcaa.usersmanagement.domain.model.QueryResultModel;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

/** Estrategia Excel (.xlsx) con Apache POI: titulo, filtro, fecha y la tabla de resultados. */
public final class ExcelReportExporter implements ReportExporterPort {

  @Override
  public ExportFormat format() {
    return ExportFormat.EXCEL;
  }

  @Override
  public Path export(final QueryResultModel result, final Path outputDirectory) {
    final Path file = ReportFiles.target(result, outputDirectory, format());
    try (XSSFWorkbook workbook = new XSSFWorkbook();
        OutputStream out = Files.newOutputStream(file)) {
      final Sheet sheet = workbook.createSheet("Resultado");
      final CellStyle bold = workbook.createCellStyle();
      final Font boldFont = workbook.createFont();
      boldFont.setBold(true);
      bold.setFont(boldFont);
      final CellStyle header = workbook.createCellStyle();
      header.cloneStyleFrom(bold);
      header.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
      header.setFillPattern(FillPatternType.SOLID_FOREGROUND);

      int r = 0;
      final Row title = sheet.createRow(r++);
      title.createCell(0).setCellValue(result.getQueryName());
      title.getCell(0).setCellStyle(bold);
      sheet.createRow(r++).createCell(0).setCellValue("Filtro: " + result.getFilter());
      sheet.createRow(r++).createCell(0).setCellValue(
          "Fecha: " + ReportFiles.DISPLAY.format(result.getExecutedAt()) + "   Registros: " + result.rowCount());
      r++;

      final List<String> columns = result.getColumns();
      final Row headerRow = sheet.createRow(r++);
      for (int c = 0; c < columns.size(); c++) {
        headerRow.createCell(c).setCellValue(columns.get(c));
        headerRow.getCell(c).setCellStyle(header);
      }
      for (final List<String> values : result.getRows()) {
        final Row row = sheet.createRow(r++);
        for (int c = 0; c < values.size(); c++) {
          final String value = values.get(c);
          if (value.matches("-?\\d+(\\.\\d+)?")) {
            row.createCell(c).setCellValue(Double.parseDouble(value));
          } else {
            row.createCell(c).setCellValue(value);
          }
        }
      }
      for (int c = 0; c < columns.size(); c++) {
        sheet.autoSizeColumn(c);
      }
      workbook.write(out);
    } catch (final IOException exception) {
      throw ReportExportException.becauseWriteFailed(format().getLabel(), exception);
    }
    return file;
  }
}
