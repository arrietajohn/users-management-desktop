package com.jcaa.usersmanagement.domain.enums;

import java.util.Optional;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Consultas del CEA 23 (Procesos Politicos) que se pueden ejecutar desde la consola. caseNumber es
 * el numero que tiene la consulta en el listado del documento del caso.
 */
@Getter
@RequiredArgsConstructor
public enum CeaQuery {
  VOTERS_BY_TABLE_IN_COMMUNE(
      1, 2, "Consultar la cantidad de votantes por mesa en una comuna especifica", "Comuna"),
  TABLE_OFFICERS_BY_SITE(
      2, 7, "Listar los vocales de mesa en un local de votacion determinado", "Local de votacion"),
  TURNOUT_BY_COMMUNE(3, 8, "Obtener el porcentaje de participacion electoral por comuna", null),
  COUNT_RESULTS_BY_TABLE(
      4, 9, "Mostrar los resultados del escrutinio de votos en una mesa especifica", "Id de la mesa"),
  VOTES_BY_CANDIDATE_IN_COMMUNE(
      5,
      12,
      "Obtener el numero de votos recibidos por cada candidato en una comuna especifica",
      "Comuna");

  private final int menuNumber;
  private final int caseNumber;
  private final String title;
  private final String parameterLabel;

  public boolean requiresParameter() {
    return parameterLabel != null;
  }

  public static Optional<CeaQuery> fromMenuNumber(final int number) {
    for (final CeaQuery query : values()) {
      if (query.menuNumber == number) {
        return Optional.of(query);
      }
    }
    return Optional.empty();
  }
}
