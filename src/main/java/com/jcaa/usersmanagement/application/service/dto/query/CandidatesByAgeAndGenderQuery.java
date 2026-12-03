package com.jcaa.usersmanagement.application.service.dto.query;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/** Filtros de la consulta 2: rango de edad (en anos cumplidos) y sexo (M, F u O). */
public record CandidatesByAgeAndGenderQuery(
    @NotNull(message = "minimum age is required")
        @Min(value = 0, message = "minimum age must be 0 or greater")
        @Max(value = 120, message = "minimum age must be 120 or less")
        Integer minimumAge,
    @NotNull(message = "maximum age is required")
        @Min(value = 0, message = "maximum age must be 0 or greater")
        @Max(value = 120, message = "maximum age must be 120 or less")
        Integer maximumAge,
    @NotBlank(message = "gender must not be blank")
        @Pattern(regexp = "^[MFOmfo]$", message = "gender must be M, F or O")
        String gender) {

  @AssertTrue(message = "minimum age must not be greater than maximum age")
  public boolean isAgeRangeValid() {
    return minimumAge == null || maximumAge == null || minimumAge <= maximumAge;
  }
}
