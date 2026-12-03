package com.jcaa.usersmanagement.application.port.in;

import com.jcaa.usersmanagement.application.service.dto.query.CandidatePerformanceQuery;
import com.jcaa.usersmanagement.domain.model.QueryReport;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

/** Consulta 4 del CEA: desempeno historico de un candidato. */
public interface GetCandidatePerformanceUseCase {
  QueryReport execute(@NotNull @Valid CandidatePerformanceQuery query);
}
