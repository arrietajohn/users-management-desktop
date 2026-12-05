package com.jcaa.usersmanagement.application.service;

import com.jcaa.usersmanagement.application.port.in.RunCeaQueryUseCase;
import com.jcaa.usersmanagement.application.port.out.CeaQueryPort;
import com.jcaa.usersmanagement.application.service.dto.command.RunCeaQueryCommand;
import com.jcaa.usersmanagement.domain.enums.CeaQuery;
import com.jcaa.usersmanagement.domain.exception.InvalidQueryParameterException;
import com.jcaa.usersmanagement.domain.model.QueryResultModel;
import java.util.Objects;
import lombok.RequiredArgsConstructor;

/** Valida el filtro de la consulta elegida y la delega al puerto de salida correspondiente. */
@RequiredArgsConstructor
public final class RunCeaQueryService implements RunCeaQueryUseCase {

  private final CeaQueryPort ceaQueryPort;

  @Override
  public QueryResultModel execute(final RunCeaQueryCommand command) {
    final CeaQuery query = Objects.requireNonNull(command.query(), "query must not be null");
    final String parameter = normalize(command.parameter());
    if (query.requiresParameter() && parameter.isEmpty()) {
      throw InvalidQueryParameterException.becauseRequired(query.getParameterLabel());
    }
    return switch (query) {
      case VOTERS_BY_TABLE_IN_COMMUNE -> ceaQueryPort.findVotersByTableInCommune(parameter);
      case TABLE_OFFICERS_BY_SITE -> ceaQueryPort.findTableOfficersBySite(parameter);
      case TURNOUT_BY_COMMUNE -> ceaQueryPort.findTurnoutByCommune();
      case COUNT_RESULTS_BY_TABLE -> ceaQueryPort.findCountResultsByTable(toTableId(parameter));
      case VOTES_BY_CANDIDATE_IN_COMMUNE -> ceaQueryPort.findVotesByCandidateInCommune(parameter);
    };
  }

  private static String normalize(final String value) {
    return value == null ? "" : value.trim();
  }

  private static int toTableId(final String value) {
    final int id;
    try {
      id = Integer.parseInt(value);
    } catch (final NumberFormatException exception) {
      throw InvalidQueryParameterException.becauseNotPositiveNumber(value);
    }
    if (id <= 0) {
      throw InvalidQueryParameterException.becauseNotPositiveNumber(value);
    }
    return id;
  }
}
