
package com.jcaa.usersmanagement.infrastructure.adapter.export;

import com.jcaa.usersmanagement.application.port.out.ReportExportStrategy;
import com.jcaa.usersmanagement.domain.model.QueryResult;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

public final class ExcelExporter implements ReportExportStrategy {

    @Override
    public String extension() {
        return "xlsx";
    }

    @Override
    public void export(QueryResult result, Path destination)
            throws IOException {

        try (Workbook workbook = new XSSFWorkbook()) {

            Sheet sheet = workbook.createSheet("Reporte CEA");

            CellStyle headerStyle = workbook.createCellStyle();

            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setColor(IndexedColors.WHITE.getIndex());

            headerStyle.setFont(headerFont);

            headerStyle.setFillForegroundColor(
                    IndexedColors.DARK_BLUE.getIndex());

            headerStyle.setFillPattern(
                    FillPatternType.SOLID_FOREGROUND);

            sheet.createRow(0).createCell(0)
                    .setCellValue("SISTEMA DE SERVICIO MILITAR");

            sheet.createRow(1).createCell(0)
                    .setCellValue(result.name());

            sheet.createRow(2).createCell(0)
                    .setCellValue("Fecha: " + LocalDateTime.now());

            sheet.createRow(3).createCell(0)
                    .setCellValue("Total: " + result.rowCount());

            Row header = sheet.createRow(5);

            for (int i = 0; i < result.columns().size(); i++) {

                Cell cell = header.createCell(i);

                cell.setCellValue(result.columns().get(i));
                cell.setCellStyle(headerStyle);
            }

            int rowNumber = 6;

            for (List<Object> values : result.rows()) {

                Row row = sheet.createRow(rowNumber++);

                for (int i = 0; i < values.size(); i++) {

                    Cell cell = row.createCell(i);

                    Object value = values.get(i);

                    if (value instanceof Number number) {

                        cell.setCellValue(number.doubleValue());

                    } else if (value instanceof Boolean bool) {

                        cell.setCellValue(bool);

                    } else {

                        cell.setCellValue(
                                value == null ? "" : value.toString());
                    }
                }
            }

            for (int i = 0; i < result.columns().size(); i++) {

                sheet.autoSizeColumn(i);

                sheet.setColumnWidth(i, Math.min(
                        Math.max(sheet.getColumnWidth(i), 3500),
                        18000));
            }

            sheet.createFreezePane(0, 6);

            try (OutputStream output =
                         Files.newOutputStream(destination)) {

                workbook.write(output);
            }
        }
    }
}
