package com.jcaa.usersmanagement.infrastructure.adapter.export;

import com.jcaa.usersmanagement.application.port.out.ReportExporterPort;
import com.jcaa.usersmanagement.domain.enums.ExportFormat;
import com.jcaa.usersmanagement.domain.exception.ReportExportException;
import com.jcaa.usersmanagement.domain.model.QueryResultModel;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import java.awt.Color;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** Estrategia PDF con OpenPDF: encabezado del reporte y una tabla con los resultados. */
public final class PdfReportExporter implements ReportExporterPort {

  private static final Font TITLE = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 13);
  private static final Font TEXT = FontFactory.getFont(FontFactory.HELVETICA, 10);
  private static final Font HEADER = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9);
  private static final Font CELL = FontFactory.getFont(FontFactory.HELVETICA, 9);

  @Override
  public ExportFormat format() {
    return ExportFormat.PDF;
  }

  @Override
  public Path export(final QueryResultModel result, final Path outputDirectory) {
    final Path file = ReportFiles.target(result, outputDirectory, format());
    final List<String> columns = result.getColumns();
    final Document document =
        new Document(columns.size() > 4 ? PageSize.LETTER.rotate() : PageSize.LETTER, 36, 36, 40, 36);
    try (OutputStream out = Files.newOutputStream(file)) {
      PdfWriter.getInstance(document, out);
      document.open();
      document.add(new Paragraph("Sistema de conteo paralelo - CEA 23 Procesos Politicos", TEXT));
      document.add(new Paragraph(result.getQueryName(), TITLE));
      document.add(new Paragraph("Filtro: " + result.getFilter(), TEXT));
      document.add(new Paragraph("Fecha: " + ReportFiles.DISPLAY.format(result.getExecutedAt())
          + "    Registros: " + result.rowCount(), TEXT));
      document.add(new Paragraph(" "));

      final PdfPTable table = new PdfPTable(columns.size());
      table.setWidthPercentage(100);
      table.setHeaderRows(1);
      for (final String column : columns) {
        final PdfPCell cell = new PdfPCell(new Phrase(column, HEADER));
        cell.setBackgroundColor(new Color(220, 230, 240));
        cell.setPadding(4);
        table.addCell(cell);
      }
      for (final List<String> row : result.getRows()) {
        for (final String value : row) {
          final PdfPCell cell = new PdfPCell(new Phrase(value, CELL));
          cell.setPadding(3);
          if (value.matches("-?\\d+(\\.\\d+)?")) {
            cell.setHorizontalAlignment(Element.ALIGN_RIGHT);
          }
          table.addCell(cell);
        }
      }
      document.add(table);
      document.close();
    } catch (final IOException | DocumentException exception) {
      throw ReportExportException.becauseWriteFailed(format().getLabel(), exception);
    }
    return file;
  }
}
