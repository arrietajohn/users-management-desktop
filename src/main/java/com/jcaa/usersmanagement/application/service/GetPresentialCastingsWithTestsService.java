package com.jcaa.usersmanagement.application.service;

import com.jcaa.usersmanagement.application.port.in.GetPresentialCastingsWithTestsUseCase;
import com.jcaa.usersmanagement.application.port.out.FindPresentialCastingsWithTestsPort;
import com.jcaa.usersmanagement.application.service.dto.query.PresentialCastingsWithTestsQuery;
import com.jcaa.usersmanagement.domain.model.QueryReport;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import java.util.Map;
import java.util.Set;
import lombok.RequiredArgsConstructor;

/** Consulta 5: listar los castings presenciales con al menos N pruebas individuales. */
@RequiredArgsConstructor
public final class GetPresentialCastingsWithTestsService
    implements GetPresentialCastingsWithTestsUseCase {

  private final FindPresentialCastingsWithTestsPort findPresentialCastingsWithTestsPort;
  private final Validator validator;

  @Override
  public QueryReport execute(final PresentialCastingsWithTestsQuery query) {
    validateQuery(query);
    return findPresentialCastingsWithTestsPort.findPresentialCastingsWithTests(
        query.minimumTests(), Map.of("Minimo de pruebas", String.valueOf(query.minimumTests())));
  }

  private void validateQuery(final PresentialCastingsWithTestsQuery query) {
    final Set<ConstraintViolation<PresentialCastingsWithTestsQuery>> violations =
        validator.validate(query);
    if (!violations.isEmpty()) {
      throw new ConstraintViolationException(violations);
    }
  }
}
