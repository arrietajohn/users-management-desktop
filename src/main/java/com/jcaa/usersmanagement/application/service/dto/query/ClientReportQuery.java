package com.jcaa.usersmanagement.application.service.dto.query;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Filtro por cliente para las consultas 1 (castings del cliente) y 3 (rentabilidad). */
public record ClientReportQuery(
    @NotBlank(message = "client code must not be blank")
        @Size(max = 10, message = "client code must have at most 10 characters")
        String clientCode) {}
