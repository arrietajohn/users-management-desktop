package com.jcaa.usersmanagement.domain.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Consultas del Caso de Estudio Asignado (Agencia de Castings) implementadas en la aplicacion.
 *
 * <p>{@code title} es el enunciado original del listado de consultas del Ejercicio 3.
 */
@Getter
@RequiredArgsConstructor
public enum CeaQuery {
  CASTINGS_BY_CLIENT(1, "Listar los castings contratados por un cliente en particular"),
  CANDIDATES_BY_AGE_AND_GENDER(2, "Filtrar los candidatos por edad y genero"),
  CLIENT_PROFITABILITY(3, "Identificar la rentabilidad de un cliente en particular"),
  CANDIDATE_PERFORMANCE(4, "Obtener detalles del desempeno historico de un candidato"),
  PRESENTIAL_CASTINGS_WITH_TESTS(
      5, "Listar los castings presenciales con al menos una prueba individual");

  private final int number;
  private final String title;
}
