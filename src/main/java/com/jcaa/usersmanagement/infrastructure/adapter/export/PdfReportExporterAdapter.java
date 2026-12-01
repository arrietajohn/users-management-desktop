package com.jcaa.usersmanagement.infrastructure.adapter.export;

import com.jcaa.usersmanagement.application.port.out.report.ReportExporterPort;
import com.jcaa.usersmanagement.application.service.dto.report.ReportColumn;
import com.jcaa.usersmanagement.application.service.dto.report.ReportExportRequest;
import com.jcaa.usersmanagement.application.service.dto.report.ReportExportResponse;
import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import java.awt.Color;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public final class PdfReportExporterAdapter implements ReportExporterPort {
  @Override public String format() { return "pdf"; }

  @Override
  public ReportExportResponse export(final ReportExportRequest request) {
    final Path out = Path.of(request.outputPath());
    try {
      if (out.getParent() != null) Files.createDirectories(out.getParent());
      final Document doc = new Document(PageSize.A4.rotate(), 36, 36, 36, 36);
      PdfWriter.getInstance(doc, Files.newOutputStream(out));
      doc.open();
      final Font titleFont = new Font(Font.HELVETICA, 14, Font.BOLD);
      final Font metaFont = new Font(Font.HELVETICA, 10, Font.NORMAL);
      doc.add(new Paragraph(request.report().name(), titleFont));
      doc.add(new Paragraph("Code: " + request.report().code() + " | Generated: " + LocalDateTime.now() + " | Records: " + request.report().totalRecords(), metaFont));
      doc.add(new Paragraph(" "));

      final List<ReportColumn> cols = request.report().columns();
      final PdfPTable table = new PdfPTable(cols.size());
      table.setWidthPercentage(100);
      final Font headerFont = new Font(Font.HELVETICA, 9, Font.BOLD, Color.WHITE);
      for (final ReportColumn col : cols) {
        final PdfPCell cell = new PdfPCell(new Phrase(col.label(), headerFont));
        cell.setBackgroundColor(new Color(60, 60, 60));
        cell.setHorizontalAlignment(Element.ALIGN_LEFT);
        table.addCell(cell);
      }
      final Font cellFont = new Font(Font.HELVETICA, 8, Font.NORMAL);
      for (final Map<String, Object> row : request.report().rows()) {
        for (final ReportColumn col : cols) {
          final Object v = row.get(col.key());
          table.addCell(new Phrase(v == null ? "" : String.valueOf(v), cellFont));
        }
      }
      doc.add(table);
      doc.close();
      return new ReportExportResponse(format(), out.toAbsolutePath().toString(), request.report().totalRecords());
    } catch (final IOException e) {
      throw new IllegalStateException("Failed to export PDF report", e);
    }
  }
}
