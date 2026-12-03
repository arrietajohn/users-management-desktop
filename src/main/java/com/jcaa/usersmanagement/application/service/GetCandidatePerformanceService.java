package com.jcaa.usersmanagement.application.service;

import com.jcaa.usersmanagement.application.port.in.GetCandidatePerformanceUseCase;
import com.jcaa.usersmanagement.application.port.out.FindCandidatePerformancePort;
import com.jcaa.usersmanagement.application.service.dto.query.CandidatePerformanceQuery;
import com.jcaa.usersmanagement.domain.model.QueryReport;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import lombok.RequiredArgsConstructor;

/** Consulta 4: obtener detalles del desempeno historico de un candidato. */
@RequiredArgsConstructor
public final class GetCandidatePerformanceService implements GetCandidatePerformanceUseCase {

  private final FindCandidatePerformancePort findCandidatePerformancePort;
  private final Validator validator;

  @Override
  public QueryReport execute(final CandidatePerformanceQuery query) {
    validateQuery(query);
    final String candidateCode = query.candidateCode().trim().toUpperCase(Locale.ROOT);
    return findCandidatePerformancePort.findCandidatePerformance(
        candidateCode, Map.of("Codigo del candidato", candidateCode));
  }

  private void validateQuery(final CandidatePerformanceQuery query) {
    final Set<ConstraintViolation<CandidatePerformanceQuery>> violations =
        validator.validate(query);
    if (!violations.isEmpty()) {
      throw new ConstraintViolationException(violations);
    }
  }
}
