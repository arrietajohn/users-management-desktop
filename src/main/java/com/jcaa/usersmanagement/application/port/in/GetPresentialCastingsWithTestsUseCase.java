package com.jcaa.usersmanagement.application.port.in;

import com.jcaa.usersmanagement.application.service.dto.query.PresentialCastingsWithTestsQuery;
import com.jcaa.usersmanagement.domain.model.QueryReport;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

/** Consulta 5 del CEA: castings presenciales con pruebas individuales. */
public interface GetPresentialCastingsWithTestsUseCase {
  QueryReport execute(@NotNull @Valid PresentialCastingsWithTestsQuery query);
}
