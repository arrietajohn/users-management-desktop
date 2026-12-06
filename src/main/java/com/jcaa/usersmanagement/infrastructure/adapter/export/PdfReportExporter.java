package com.jcaa.usersmanagement.infrastructure.adapter.export;

import com.jcaa.usersmanagement.application.port.out.ReportExporterStrategy;
import com.jcaa.usersmanagement.domain.exception.ReportExportException;
import com.jcaa.usersmanagement.domain.model.ConsultaCeaResultado;
import com.lowagie.text.Document;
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
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;

/** Estrategia de exportación a PDF (OpenPDF): título, metadatos y tabla con encabezado repetido. */
public final class PdfReportExporter implements ReportExporterStrategy {

  private static final Font TITULO = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 15);
  private static final Font DETALLE = FontFactory.getFont(FontFactory.HELVETICA, 9);
  private static final Font ENCABEZADO = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8);
  private static final Font CELDA = FontFactory.getFont(FontFactory.HELVETICA, 8);
  private static final Color GRIS = new Color(225, 225, 225);

  @Override
  public String formato() {
    return "PDF";
  }

  @Override
  public String extension() {
    return "pdf";
  }

  @Override
  public Path exportar(final ConsultaCeaResultado resultado, final Path directorioSalida) {
    try {
      final Path archivo = ReportFiles.resolve(directorioSalida, resultado, extension());
      try (OutputStream salida = Files.newOutputStream(archivo)) {
        final Document documento = new Document(PageSize.A4.rotate(), 28, 28, 28, 28);
        PdfWriter.getInstance(documento, salida);
        documento.open();
        documento.add(new Paragraph("Reporte: " + resultado.nombreConsulta(), TITULO));
        documento.add(new Paragraph("Fecha: " + ReportFiles.fecha(resultado), DETALLE));
        documento.add(new Paragraph("Filtros: " + ReportFiles.parametros(resultado), DETALLE));
        documento.add(new Paragraph("Registros: " + resultado.cantidadRegistros(), DETALLE));
        documento.add(new Paragraph(" "));
        documento.add(construirTabla(resultado));
        documento.close();
      }
      return archivo;
    } catch (final Exception exception) {
      // DocumentException (según la versión de OpenPDF) puede ser comprobada o no: se captura todo.
      throw ReportExportException.becauseExportFailed(formato(), exception);
    }
  }

  private static PdfPTable construirTabla(final ConsultaCeaResultado resultado) {
    final int columnas = resultado.columnas().size();
    final PdfPTable tabla = new PdfPTable(columnas);
    tabla.setWidthPercentage(100);
    tabla.setHeaderRows(1);

    for (final String columna : resultado.columnas()) {
      final PdfPCell celda = new PdfPCell(new Phrase(columna, ENCABEZADO));
      celda.setBackgroundColor(GRIS);
      celda.setHorizontalAlignment(Element.ALIGN_CENTER);
      tabla.addCell(celda);
    }
    resultado.filas().forEach(
        fila -> {
          for (final String columna : resultado.columnas()) {
            tabla.addCell(new PdfPCell(new Phrase(ReportFiles.texto(fila.get(columna)), CELDA)));
          }
        });
    return tabla;
  }
}
