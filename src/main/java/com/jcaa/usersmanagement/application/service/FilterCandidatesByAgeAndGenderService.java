package com.jcaa.usersmanagement.application.service;

import com.jcaa.usersmanagement.application.port.in.FilterCandidatesByAgeAndGenderUseCase;
import com.jcaa.usersmanagement.application.port.out.FindCandidatesByBirthDateAndGenderPort;
import com.jcaa.usersmanagement.application.service.dto.query.CandidatesByAgeAndGenderQuery;
import com.jcaa.usersmanagement.domain.model.QueryReport;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import java.time.Clock;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import lombok.RequiredArgsConstructor;

/**
 * Consulta 2: filtrar los candidatos por edad y genero.
 *
 * <p>La edad se convierte en un rango de fechas de nacimiento: quien tiene entre {@code minimo} y
 * {@code maximo} anos cumplidos nacio despues de hoy menos ({@code maximo} + 1) anos y a mas tardar
 * hoy menos {@code minimo} anos.
 */
@RequiredArgsConstructor
public final class FilterCandidatesByAgeAndGenderService
    implements FilterCandidatesByAgeAndGenderUseCase {

  private final FindCandidatesByBirthDateAndGenderPort findCandidatesPort;
  private final Validator validator;
  private final Clock clock;

  @Override
  public QueryReport execute(final CandidatesByAgeAndGenderQuery query) {
    validateQuery(query);

    final LocalDate today = LocalDate.now(clock);
    final LocalDate bornTo = today.minusYears(query.minimumAge());
    final LocalDate bornFrom = today.minusYears(query.maximumAge() + 1L).plusDays(1);
    final String gender = query.gender().trim().toUpperCase(Locale.ROOT);

    final Map<String, String> filters = new LinkedHashMap<>();
    filters.put("Edad minima", String.valueOf(query.minimumAge()));
    filters.put("Edad maxima", String.valueOf(query.maximumAge()));
    filters.put("Sexo", gender);

    return findCandidatesPort.findCandidatesByBirthDateAndGender(bornFrom, bornTo, gender, filters);
  }

  private void validateQuery(final CandidatesByAgeAndGenderQuery query) {
    final Set<ConstraintViolation<CandidatesByAgeAndGenderQuery>> violations =
        validator.validate(query);
    if (!violations.isEmpty()) {
      throw new ConstraintViolationException(violations);
    }
  }
}
