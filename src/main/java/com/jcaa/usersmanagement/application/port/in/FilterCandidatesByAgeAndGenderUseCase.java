package com.jcaa.usersmanagement.application.port.in;

import com.jcaa.usersmanagement.application.service.dto.query.CandidatesByAgeAndGenderQuery;
import com.jcaa.usersmanagement.domain.model.QueryReport;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

/** Consulta 2 del CEA: candidatos filtrados por edad y genero. */
public interface FilterCandidatesByAgeAndGenderUseCase {
  QueryReport execute(@NotNull @Valid CandidatesByAgeAndGenderQuery query);
}
