package com.jcaa.usersmanagement.application.port.out;

import com.jcaa.usersmanagement.domain.model.QueryResultModel;

/** Puerto de salida hacia la base de datos del CEA 23. Cada metodo es una consulta del caso. */
public interface CeaQueryPort {

  /** Consulta 2: votantes registrados y votos emitidos por mesa en una comuna. */
  QueryResultModel findVotersByTableInCommune(String commune);

  /** Consulta 7: vocales (con su cargo) de las mesas de un local de votacion. */
  QueryResultModel findTableOfficersBySite(String siteName);

  /** Consulta 8: porcentaje de participacion electoral por comuna. */
  QueryResultModel findTurnoutByCommune();

  /** Consulta 9: acta de escrutinio de una mesa (candidatos, nulos y blancos). */
  QueryResultModel findCountResultsByTable(int tableId);

  /** Consulta 12: votos de cada candidato en una comuna. */
  QueryResultModel findVotesByCandidateInCommune(String commune);
}
