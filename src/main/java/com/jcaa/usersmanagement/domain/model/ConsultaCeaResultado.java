package com.jcaa.usersmanagement.domain.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Resultado tabular e inmutable de una consulta del CEA. Es el objeto que viaja desde el puerto de
 * consulta (JDBC) hacia los exportadores (Strategy) y la notificación por correo.
 *
 * <p>Los valores de cada fila conservan su tipo (números como {@link Number}, fechas ya
 * formateadas como texto, {@code null} cuando la columna no tiene dato) para que Excel y JSON
 * puedan escribir números reales y no texto.
 */
public record ConsultaCeaResultado(
    String nombreConsulta,
    Map<String, String> parametros,
    List<String> columnas,
    List<Map<String, Object>> filas,
    LocalDateTime generadoEn) {

  public ConsultaCeaResultado {
    Objects.requireNonNull(nombreConsulta, "El nombre de la consulta es requerido.");
    Objects.requireNonNull(parametros, "Los parámetros son requeridos (pueden ir vacíos).");
    Objects.requireNonNull(columnas, "Las columnas son requeridas.");
    Objects.requireNonNull(filas, "Las filas son requeridas (pueden ir vacías).");
    Objects.requireNonNull(generadoEn, "La fecha de generación es requerida.");

    parametros = Collections.unmodifiableMap(new LinkedHashMap<>(parametros));
    columnas = List.copyOf(columnas);

    final List<Map<String, Object>> copiaFilas = new ArrayList<>(filas.size());
    for (final Map<String, Object> fila : filas) {
      copiaFilas.add(Collections.unmodifiableMap(new LinkedHashMap<>(fila)));
    }
    filas = Collections.unmodifiableList(copiaFilas);
  }

  public int cantidadRegistros() {
    return filas.size();
  }
}
