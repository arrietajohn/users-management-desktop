package com.jcaa.usersmanagement.infrastructure.adapter.export;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import com.jcaa.usersmanagement.application.model.ReportData;
import com.jcaa.usersmanagement.application.port.out.ReportExporterPort;

public final class ExcelReportExporterAdapter implements ReportExporterPort {

    @Override
    public String getFormat() {
        return "EXCEL";
    }

    @Override
    public Path export(
            final ReportData reportData,
            final Path outputPath
    ) throws IOException {

        if (reportData == null) {
            throw new IllegalArgumentException(
                    "Los datos del reporte no pueden ser nulos"
            );
        }

        if (outputPath == null) {
            throw new IllegalArgumentException(
                    "La ruta del archivo no puede ser nula"
            );
        }

        final Path parent = outputPath.toAbsolutePath().getParent();

        if (parent != null) {
            Files.createDirectories(parent);
        }

        try (Workbook workbook = new XSSFWorkbook()) {

            final Sheet sheet = workbook.createSheet(
                    reportData.title().length() > 31
                            ? reportData.title().substring(0, 31)
                            : reportData.title()
            );

            final CellStyle headerStyle = createHeaderStyle(workbook);

            createHeaderRow(sheet, reportData.headers(), headerStyle);

            createDataRows(sheet, reportData.rows());

            for (int column = 0;
                 column < reportData.headers().size();
                 column++) {
                sheet.autoSizeColumn(column);
            }

            try (var outputStream = Files.newOutputStream(outputPath)) {
                workbook.write(outputStream);
            }
        }

        return outputPath;
    }

    private static CellStyle createHeaderStyle(final Workbook workbook) {

        final Font font = workbook.createFont();
        font.setBold(true);

        final CellStyle style = workbook.createCellStyle();
        style.setFont(font);

        return style;
    }

    private static void createHeaderRow(
            final Sheet sheet,
            final List<String> headers,
            final CellStyle headerStyle
    ) {

        final Row headerRow = sheet.createRow(0);

        for (int column = 0; column < headers.size(); column++) {
            final Cell cell = headerRow.createCell(column);
            cell.setCellValue(headers.get(column));
            cell.setCellStyle(headerStyle);
        }
    }

    private static void createDataRows(
            final Sheet sheet,
            final List<List<Object>> rows
    ) {

        for (int rowIndex = 0; rowIndex < rows.size(); rowIndex++) {

            final Row excelRow = sheet.createRow(rowIndex + 1);
            final List<Object> rowData = rows.get(rowIndex);

            for (int column = 0; column < rowData.size(); column++) {

                final Cell cell = excelRow.createCell(column);
                setCellValue(cell, rowData.get(column));
            }
        }
    }

    private static void setCellValue(
            final Cell cell,
            final Object value
    ) {

        if (value == null) {
            cell.setBlank();
        } else if (value instanceof String text) {
            cell.setCellValue(text);
        } else if (value instanceof Integer number) {
            cell.setCellValue(number);
        } else if (value instanceof Long number) {
            cell.setCellValue(number.doubleValue());
        } else if (value instanceof Double number) {
            cell.setCellValue(number);
        } else if (value instanceof BigDecimal number) {
            cell.setCellValue(number.doubleValue());
        } else if (value instanceof Boolean booleanValue) {
            cell.setCellValue(booleanValue);
        } else if (value instanceof LocalDate date) {
            cell.setCellValue(date.toString());
        } else {
            cell.setCellValue(value.toString());
        }
    }
}