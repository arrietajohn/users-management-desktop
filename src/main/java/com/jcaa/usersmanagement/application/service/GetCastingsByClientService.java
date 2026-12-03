package com.jcaa.usersmanagement.application.service;

import com.jcaa.usersmanagement.application.port.in.GetCastingsByClientUseCase;
import com.jcaa.usersmanagement.application.port.out.FindCastingsByClientPort;
import com.jcaa.usersmanagement.application.service.dto.query.ClientReportQuery;
import com.jcaa.usersmanagement.domain.model.QueryReport;
import com.jcaa.usersmanagement.domain.valueobject.ClientCode;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import java.util.Map;
import java.util.Set;
import lombok.RequiredArgsConstructor;

/** Consulta 1: listar los castings contratados por un cliente en particular. */
@RequiredArgsConstructor
public final class GetCastingsByClientService implements GetCastingsByClientUseCase {

  private final FindCastingsByClientPort findCastingsByClientPort;
  private final Validator validator;

  @Override
  public QueryReport execute(final ClientReportQuery query) {
    validateQuery(query);
    final ClientCode clientCode = new ClientCode(query.clientCode());
    return findCastingsByClientPort.findCastingsByClient(
        clientCode, Map.of("Codigo del cliente", clientCode.value()));
  }

  private void validateQuery(final ClientReportQuery query) {
    final Set<ConstraintViolation<ClientReportQuery>> violations = validator.validate(query);
    if (!violations.isEmpty()) {
      throw new ConstraintViolationException(violations);
    }
  }
}
