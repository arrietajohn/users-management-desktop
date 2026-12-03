package com.jcaa.usersmanagement.application.service;

import com.jcaa.usersmanagement.application.port.in.GetClientProfitabilityUseCase;
import com.jcaa.usersmanagement.application.port.out.GetClientProfitabilityPort;
import com.jcaa.usersmanagement.application.service.dto.query.ClientReportQuery;
import com.jcaa.usersmanagement.domain.model.QueryReport;
import com.jcaa.usersmanagement.domain.valueobject.ClientCode;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import java.util.Map;
import java.util.Set;
import lombok.RequiredArgsConstructor;

/**
 * Consulta 3: identificar la rentabilidad de un cliente en particular (cantidad de castings,
 * ingreso total, costo promedio y casting de mayor valor).
 */
@RequiredArgsConstructor
public final class GetClientProfitabilityService implements GetClientProfitabilityUseCase {

  private final GetClientProfitabilityPort getClientProfitabilityPort;
  private final Validator validator;

  @Override
  public QueryReport execute(final ClientReportQuery query) {
    validateQuery(query);
    final ClientCode clientCode = new ClientCode(query.clientCode());
    return getClientProfitabilityPort.getClientProfitability(
        clientCode, Map.of("Codigo del cliente", clientCode.value()));
  }

  private void validateQuery(final ClientReportQuery query) {
    final Set<ConstraintViolation<ClientReportQuery>> violations = validator.validate(query);
    if (!violations.isEmpty()) {
      throw new ConstraintViolationException(violations);
    }
  }
}
