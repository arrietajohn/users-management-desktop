package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io;

import com.jcaa.usersmanagement.domain.model.ConsultaCeaResultado;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

/** Imprime un {@link ConsultaCeaResultado} como tabla de texto en la consola. */
public final class CeaResultPrinter {

  private static final int ANCHO_MAXIMO_COLUMNA = 32;
  private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

  private final ConsoleIO console;

  public CeaResultPrinter(final ConsoleIO console) {
    this.console = console;
  }

  public void print(final ConsultaCeaResultado resultado) {
    console.println();
    console.println("  Consulta : " + resultado.nombreConsulta());
    console.println("  Fecha    : " + resultado.generadoEn().format(FECHA));
    console.println("  Filtros  : " + (resultado.parametros().isEmpty() ? "(ninguno)" : resultado.parametros()));
    console.println("  Registros: " + resultado.cantidadRegistros());
    console.println();

    if (resultado.filas().isEmpty()) {
      console.println("  (la consulta no devolvió resultados)");
      return;
    }

    final List<String> columnas = resultado.columnas();
    final int[] anchos = calcularAnchos(resultado);
    console.println(linea(columnas, anchos));
    console.println(separador(anchos));
    for (final Map<String, Object> fila : resultado.filas()) {
      final String[] celdas = new String[columnas.size()];
      for (int i = 0; i < celdas.length; i++) {
        celdas[i] = texto(fila.get(columnas.get(i)));
      }
      console.println(linea(List.of(celdas), anchos));
    }
  }

  private static int[] calcularAnchos(final ConsultaCeaResultado resultado) {
    final List<String> columnas = resultado.columnas();
    final int[] anchos = new int[columnas.size()];
    for (int i = 0; i < anchos.length; i++) {
      anchos[i] = columnas.get(i).length();
      for (final Map<String, Object> fila : resultado.filas()) {
        anchos[i] = Math.max(anchos[i], texto(fila.get(columnas.get(i))).length());
      }
      anchos[i] = Math.min(anchos[i], ANCHO_MAXIMO_COLUMNA);
    }
    return anchos;
  }

  private static String linea(final List<String> celdas, final int[] anchos) {
    final StringBuilder sb = new StringBuilder("  ");
    for (int i = 0; i < anchos.length; i++) {
      sb.append(String.format("%-" + anchos[i] + "s", recortar(celdas.get(i), anchos[i])));
      sb.append(i < anchos.length - 1 ? " | " : "");
    }
    return sb.toString();
  }

  private static String separador(final int[] anchos) {
    final StringBuilder sb = new StringBuilder("  ");
    for (int i = 0; i < anchos.length; i++) {
      sb.append("-".repeat(anchos[i]));
      sb.append(i < anchos.length - 1 ? "-+-" : "");
    }
    return sb.toString();
  }

  private static String recortar(final String texto, final int ancho) {
    return texto.length() <= ancho ? texto : texto.substring(0, Math.max(0, ancho - 3)) + "...";
  }

  private static String texto(final Object valor) {
    if (valor == null) {
      return "-";
    }
    return valor instanceof BigDecimal decimal ? decimal.toPlainString() : valor.toString();
  }
}
