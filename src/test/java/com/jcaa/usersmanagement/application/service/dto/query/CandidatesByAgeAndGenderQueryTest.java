package com.jcaa.usersmanagement.application.service.dto.query;

import static org.junit.jupiter.api.Assertions.*;

import com.jcaa.usersmanagement.infrastructure.config.ValidatorProvider;
import jakarta.validation.Validator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@DisplayName("Filtros de las consultas del CEA")
class CandidatesByAgeAndGenderQueryTest {

  private final Validator validator = ValidatorProvider.buildValidator();

  @ParameterizedTest
  @ValueSource(strings = {"M", "F", "O", "f"})
  @DisplayName("accepts a valid age range and gender")
  void shouldAcceptValidFilters(final String gender) {
    assertTrue(validator.validate(new CandidatesByAgeAndGenderQuery(18, 30, gender)).isEmpty());
  }

  @Test
  @DisplayName("rejects a minimum age greater than the maximum age")
  void shouldRejectInvertedRange() {
    assertFalse(validator.validate(new CandidatesByAgeAndGenderQuery(40, 18, "F")).isEmpty());
  }

  @ParameterizedTest
  @ValueSource(strings = {"", "X", "MF"})
  @DisplayName("rejects an invalid gender")
  void shouldRejectInvalidGender(final String gender) {
    assertFalse(validator.validate(new CandidatesByAgeAndGenderQuery(18, 30, gender)).isEmpty());
  }

  @Test
  @DisplayName("rejects missing or out of range ages")
  void shouldRejectInvalidAges() {
    assertFalse(validator.validate(new CandidatesByAgeAndGenderQuery(null, 30, "F")).isEmpty());
    assertFalse(validator.validate(new CandidatesByAgeAndGenderQuery(-1, 30, "F")).isEmpty());
    assertFalse(validator.validate(new CandidatesByAgeAndGenderQuery(18, 121, "F")).isEmpty());
  }

  @Test
  @DisplayName("validates the other query filters")
  void shouldValidateOtherQueryFilters() {
    assertTrue(validator.validate(new ClientReportQuery("CLI101")).isEmpty());
    assertFalse(validator.validate(new ClientReportQuery(" ")).isEmpty());
    assertFalse(validator.validate(new ClientReportQuery("CODIGO_MUY_LARGO")).isEmpty());
    assertTrue(validator.validate(new CandidatePerformanceQuery("CAN104")).isEmpty());
    assertFalse(validator.validate(new CandidatePerformanceQuery("")).isEmpty());
    assertTrue(validator.validate(new PresentialCastingsWithTestsQuery(1)).isEmpty());
    assertFalse(validator.validate(new PresentialCastingsWithTestsQuery(0)).isEmpty());
    assertFalse(validator.validate(new PresentialCastingsWithTestsQuery(null)).isEmpty());
  }
}
