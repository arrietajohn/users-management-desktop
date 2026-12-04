package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller;

import com.jcaa.usersmanagement.application.port.in.ExportQueryReportUseCase;
import com.jcaa.usersmanagement.application.port.in.FilterCandidatesByAgeAndGenderUseCase;
import com.jcaa.usersmanagement.application.port.in.GetCandidatePerformanceUseCase;
import com.jcaa.usersmanagement.application.port.in.GetCastingsByClientUseCase;
import com.jcaa.usersmanagement.application.port.in.GetClientProfitabilityUseCase;
import com.jcaa.usersmanagement.application.port.in.GetPresentialCastingsWithTestsUseCase;
import com.jcaa.usersmanagement.application.service.dto.query.CandidatePerformanceQuery;
import com.jcaa.usersmanagement.application.service.dto.query.CandidatesByAgeAndGenderQuery;
import com.jcaa.usersmanagement.application.service.dto.query.ClientReportQuery;
import com.jcaa.usersmanagement.application.service.dto.query.PresentialCastingsWithTestsQuery;
import com.jcaa.usersmanagement.domain.enums.ExportFormat;
import com.jcaa.usersmanagement.domain.model.ExportedReport;
import com.jcaa.usersmanagement.domain.model.QueryReport;
import lombok.RequiredArgsConstructor;

/**
 * Punto de entrada de consola para las 5 consultas del CEA. Convierte lo que escribe el usuario
 * en los filtros de cada caso de uso, retorna el {@link QueryReport} para mostrarlo y permite
 * exportarlo a JSON, Excel o PDF.
 */
@RequiredArgsConstructor
public final class CeaQueryController {

  private final GetCastingsByClientUseCase getCastingsByClientUseCase;
  private final FilterCandidatesByAgeAndGenderUseCase filterCandidatesByAgeAndGenderUseCase;
  private final GetClientProfitabilityUseCase getClientProfitabilityUseCase;
  private final GetCandidatePerformanceUseCase getCandidatePerformanceUseCase;
  private final GetPresentialCastingsWithTestsUseCase getPresentialCastingsWithTestsUseCase;
  private final ExportQueryReportUseCase exportQueryReportUseCase;

  public QueryReport castingsByClient(final String clientCode) {
    return getCastingsByClientUseCase.execute(new ClientReportQuery(clientCode));
  }

  public QueryReport candidatesByAgeAndGender(
      final Integer minimumAge, final Integer maximumAge, final String gender) {
    return filterCandidatesByAgeAndGenderUseCase.execute(
        new CandidatesByAgeAndGenderQuery(minimumAge, maximumAge, gender));
  }

  public QueryReport clientProfitability(final String clientCode) {
    return getClientProfitabilityUseCase.execute(new ClientReportQuery(clientCode));
  }

  public QueryReport candidatePerformance(final String candidateCode) {
    return getCandidatePerformanceUseCase.execute(new CandidatePerformanceQuery(candidateCode));
  }

  public QueryReport presentialCastingsWithTests(final Integer minimumTests) {
    return getPresentialCastingsWithTestsUseCase.execute(
        new PresentialCastingsWithTestsQuery(minimumTests));
  }

  public ExportedReport export(final QueryReport report, final ExportFormat format) {
    return exportQueryReportUseCase.execute(report, format);
  }
}
