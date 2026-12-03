package com.jcaa.usersmanagement.application.service.dto.query;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/** Filtro de la consulta 5: cantidad minima de pruebas individuales (por defecto 1). */
public record PresentialCastingsWithTestsQuery(
    @NotNull(message = "minimum tests is required")
        @Min(value = 1, message = "minimum tests must be 1 or greater")
        @Max(value = 1000, message = "minimum tests must be 1000 or less")
        Integer minimumTests) {}
