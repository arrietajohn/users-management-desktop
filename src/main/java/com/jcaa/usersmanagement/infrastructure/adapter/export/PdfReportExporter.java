package com.jcaa.usersmanagement.infrastructure.adapter.export;

import com.jcaa.usersmanagement.application.port.out.ReportExporterPort;
import com.jcaa.usersmanagement.domain.enums.ExportFormat;
import com.jcaa.usersmanagement.domain.exception.ReportExportException;
import com.jcaa.usersmanagement.domain.model.QueryReport;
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
import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Estrategia PDF: pagina horizontal con titulo, filtros, fecha y total, seguida de una tabla con
 * el encabezado de columnas resaltado.
 */
public final class PdfReportExporter implements ReportExporterPort {

  private static final DateTimeFormatter DATE_FORMAT =
      DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
  private static final Font TITLE_FONT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14);
  private static final Font TEXT_FONT = FontFactory.getFont(FontFactory.HELVETICA, 10);
  private static final Font HEADER_FONT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9);
  private static final Font CELL_FONT = FontFactory.getFont(FontFactory.HELVETICA, 9);
  private static final Color HEADER_COLOR = new Color(220, 220, 220);

  @Override
  public ExportFormat getFormat() {
    return ExportFormat.PDF;
  }

  @Override
  public byte[] export(final QueryReport report) {
    final ByteArrayOutputStream output = new ByteArrayOutputStream();
    final Document document = new Document(PageSize.A4.rotate());
    try {
      PdfWriter.getInstance(document, output);
      document.open();
      document.add(
          new Paragraph(
              "Consulta " + report.getQuery().getNumber() + ": " + report.getTitle(), TITLE_FONT));
      report.getFilters()
          .forEach((name, value) -> addText(document, name + ": " + value));
      addText(document, "Generada: " + report.getGeneratedAt().format(DATE_FORMAT));
      addText(document, "Total registros: " + report.getRowCount());
      document.add(new Paragraph(" ", TEXT_FONT));

      if (report.isEmpty()) {
        addText(document, "No se encontraron registros con esos filtros.");
      } else {
        document.add(buildTable(report));
      }
      document.close();
      return output.toByteArray();
    } catch (final DocumentException exception) {
      throw ReportExportException.becauseFormatFailed(getFormat().getDisplayName(), exception);
    }
  }

  private static void addText(final Document document, final String text) {
    document.add(new Paragraph(text, TEXT_FONT));
  }

  private static PdfPTable buildTable(final QueryReport report) {
    final PdfPTable table = new PdfPTable(report.getColumns().size());
    table.setWidthPercentage(100);
    table.setHeaderRows(1);
    for (final String column : report.getColumns()) {
      final PdfPCell cell = new PdfPCell(new Phrase(column, HEADER_FONT));
      cell.setBackgroundColor(HEADER_COLOR);
      cell.setHorizontalAlignment(Element.ALIGN_CENTER);
      table.addCell(cell);
    }
    for (final List<String> row : report.getRows()) {
      row.forEach(value -> table.addCell(new Phrase(value, CELL_FONT)));
    }
    return table;
  }
}
