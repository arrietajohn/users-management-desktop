package com.jcaa.usersmanagement.application.service.dto.query;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Filtro de la consulta 4: codigo del candidato. */
public record CandidatePerformanceQuery(
    @NotBlank(message = "candidate code must not be blank")
        @Size(max = 10, message = "candidate code must have at most 10 characters")
        String candidateCode) {}
