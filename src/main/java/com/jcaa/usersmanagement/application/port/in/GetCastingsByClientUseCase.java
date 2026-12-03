package com.jcaa.usersmanagement.application.port.in;

import com.jcaa.usersmanagement.application.service.dto.query.ClientReportQuery;
import com.jcaa.usersmanagement.domain.model.QueryReport;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

/** Consulta 1 del CEA: castings contratados por un cliente. */
public interface GetCastingsByClientUseCase {
  QueryReport execute(@NotNull @Valid ClientReportQuery query);
}
