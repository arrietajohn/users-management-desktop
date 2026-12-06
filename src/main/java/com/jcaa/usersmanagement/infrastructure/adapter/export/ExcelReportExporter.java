package com.jcaa.usersmanagement.infrastructure.adapter.export;

import com.jcaa.usersmanagement.application.port.out.ReportExporterStrategy;
import com.jcaa.usersmanagement.domain.exception.ReportExportException;
import com.jcaa.usersmanagement.domain.model.ConsultaCeaResultado;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

/** Estrategia de exportación a Excel (.xlsx) con Apache POI: hoja "Resultado" y hoja "Metadatos". */
public final class ExcelReportExporter implements ReportExporterStrategy {

  private static final int ANCHO_MINIMO = 10;
  private static final int ANCHO_MAXIMO = 60;

  @Override
  public String formato() {
    return "EXCEL";
  }

  @Override
  public String extension() {
    return "xlsx";
  }

  @Override
  public Path exportar(final ConsultaCeaResultado resultado, final Path directorioSalida) {
    try {
      final Path archivo = ReportFiles.resolve(directorioSalida, resultado, extension());
      try (XSSFWorkbook libro = new XSSFWorkbook();
          OutputStream salida = Files.newOutputStream(archivo)) {
        final CellStyle estiloEncabezado = crearEstiloEncabezado(libro);
        escribirResultado(libro.createSheet("Resultado"), resultado, estiloEncabezado);
        escribirMetadatos(libro.createSheet("Metadatos"), resultado, estiloEncabezado);
        libro.write(salida);
      }
      return archivo;
    } catch (final IOException | RuntimeException exception) {
      throw ReportExportException.becauseExportFailed(formato(), exception);
    }
  }

  private static CellStyle crearEstiloEncabezado(final XSSFWorkbook libro) {
    final Font negrita = libro.createFont();
    negrita.setBold(true);
    final CellStyle estilo = libro.createCellStyle();
    estilo.setFont(negrita);
    estilo.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
    estilo.setFillPattern(FillPatternType.SOLID_FOREGROUND);
    return estilo;
  }

  private static void escribirResultado(
      final Sheet hoja, final ConsultaCeaResultado resultado, final CellStyle estiloEncabezado) {
    final List<String> columnas = resultado.columnas();
    final int[] anchos = new int[columnas.size()];

    final Row encabezado = hoja.createRow(0);
    for (int c = 0; c < columnas.size(); c++) {
      final Cell celda = encabezado.createCell(c);
      celda.setCellValue(columnas.get(c));
      celda.setCellStyle(estiloEncabezado);
      anchos[c] = columnas.get(c).length();
    }

    int numeroFila = 1;
    for (final Map<String, Object> fila : resultado.filas()) {
      final Row row = hoja.createRow(numeroFila++);
      for (int c = 0; c < columnas.size(); c++) {
        final Object valor = fila.get(columnas.get(c));
        final Cell celda = row.createCell(c);
        if (valor instanceof Number numero) {
          celda.setCellValue(numero.doubleValue());
        } else {
          celda.setCellValue(ReportFiles.texto(valor));
        }
        anchos[c] = Math.max(anchos[c], ReportFiles.texto(valor).length());
      }
    }

    hoja.createFreezePane(0, 1);
    for (int c = 0; c < anchos.length; c++) {
      final int caracteres = Math.min(ANCHO_MAXIMO, Math.max(ANCHO_MINIMO, anchos[c] + 2));
      hoja.setColumnWidth(c, caracteres * 256);
    }
  }

  private static void escribirMetadatos(
      final Sheet hoja, final ConsultaCeaResultado resultado, final CellStyle estiloEncabezado) {
    final String[][] datos = {
      {"Consulta", resultado.nombreConsulta()},
      {"Generado en", ReportFiles.fecha(resultado)},
      {"Parámetros", ReportFiles.parametros(resultado)},
      {"Formato", "EXCEL (.xlsx)"},
      {"Registros", String.valueOf(resultado.cantidadRegistros())}
    };
    for (int i = 0; i < datos.length; i++) {
      final Row fila = hoja.createRow(i);
      final Cell etiqueta = fila.createCell(0);
      etiqueta.setCellValue(datos[i][0]);
      etiqueta.setCellStyle(estiloEncabezado);
      fila.createCell(1).setCellValue(datos[i][1]);
    }
    hoja.setColumnWidth(0, 18 * 256);
    hoja.setColumnWidth(1, 50 * 256);
  }
}
