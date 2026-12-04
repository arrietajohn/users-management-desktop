package com.jcaa.usersmanagement.infrastructure.adapter.export;

import com.jcaa.usersmanagement.application.port.out.ReportExporterPort;
import com.jcaa.usersmanagement.domain.enums.ExportFormat;
import com.jcaa.usersmanagement.domain.exception.ReportExportException;
import com.jcaa.usersmanagement.domain.model.QueryReport;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

/**
 * Estrategia Excel: una hoja con el titulo de la consulta, los filtros, la fecha, el encabezado
 * de columnas resaltado y una fila por registro.
 */
public final class ExcelReportExporter implements ReportExporterPort {

  private static final String SHEET_NAME = "Resultado";
  private static final DateTimeFormatter DATE_FORMAT =
      DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

  @Override
  public ExportFormat getFormat() {
    return ExportFormat.EXCEL;
  }

  @Override
  public byte[] export(final QueryReport report) {
    try (Workbook workbook = new XSSFWorkbook();
        ByteArrayOutputStream output = new ByteArrayOutputStream()) {
      final Sheet sheet = workbook.createSheet(SHEET_NAME);
      final CellStyle boldStyle = boldStyle(workbook, false);
      final CellStyle headerStyle = boldStyle(workbook, true);

      int rowIndex = 0;
      final Row titleRow = sheet.createRow(rowIndex++);
      titleRow.createCell(0).setCellValue(
          "Consulta " + report.getQuery().getNumber() + ": " + report.getTitle());
      titleRow.getCell(0).setCellStyle(boldStyle);

      for (final Map.Entry<String, String> filter : report.getFilters().entrySet()) {
        rowIndex = writePair(sheet, rowIndex, filter.getKey(), filter.getValue(), boldStyle);
      }
      rowIndex = writePair(
          sheet, rowIndex, "Generada", report.getGeneratedAt().format(DATE_FORMAT), boldStyle);
      rowIndex = writePair(
          sheet, rowIndex, "Total registros", String.valueOf(report.getRowCount()), boldStyle);
      rowIndex++;

      rowIndex = writeRow(sheet, rowIndex, report.getColumns(), headerStyle);
      for (final List<String> values : report.getRows()) {
        rowIndex = writeRow(sheet, rowIndex, values, null);
      }
      for (int column = 0; column < report.getColumns().size(); column++) {
        sheet.autoSizeColumn(column);
      }

      workbook.write(output);
      return output.toByteArray();
    } catch (final IOException exception) {
      throw ReportExportException.becauseFormatFailed(getFormat().getDisplayName(), exception);
    }
  }

  private static int writePair(
      final Sheet sheet,
      final int rowIndex,
      final String label,
      final String value,
      final CellStyle labelStyle) {
    final Row row = sheet.createRow(rowIndex);
    row.createCell(0).setCellValue(label);
    row.getCell(0).setCellStyle(labelStyle);
    row.createCell(1).setCellValue(value);
    return rowIndex + 1;
  }

  private static int writeRow(
      final Sheet sheet, final int rowIndex, final List<String> values, final CellStyle style) {
    final Row row = sheet.createRow(rowIndex);
    for (int column = 0; column < values.size(); column++) {
      row.createCell(column).setCellValue(values.get(column));
      if (style != null) {
        row.getCell(column).setCellStyle(style);
      }
    }
    return rowIndex + 1;
  }

  private static CellStyle boldStyle(final Workbook workbook, final boolean filled) {
    final Font font = workbook.createFont();
    font.setBold(true);
    final CellStyle style = workbook.createCellStyle();
    style.setFont(font);
    if (filled) {
      style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
      style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
    }
    return style;
  }
}
