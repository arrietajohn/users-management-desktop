package com.jcaa.usersmanagement.application.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import static org.mockito.ArgumentMatchers.anyString;

import com.jcaa.usersmanagement.application.port.out.FindCandidatesByBirthDateAndGenderPort;
import com.jcaa.usersmanagement.application.service.dto.query.CandidatesByAgeAndGenderQuery;
import com.jcaa.usersmanagement.domain.enums.CeaQuery;
import com.jcaa.usersmanagement.domain.model.QueryReport;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validation;
import jakarta.validation.ValidatorFactory;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@DisplayName("FilterCandidatesByAgeAndGenderService")
@ExtendWith(MockitoExtension.class)
class FilterCandidatesByAgeAndGenderServiceTest {

  private static final Clock FIXED_CLOCK =
      Clock.fixed(LocalDate.of(2026, 12, 3).atStartOfDay().toInstant(ZoneOffset.UTC), ZoneOffset.UTC);

  @Mock private FindCandidatesByBirthDateAndGenderPort port;

  private FilterCandidatesByAgeAndGenderService service;

  @BeforeEach
  void setUp() {
    try (final ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
      service =
          new FilterCandidatesByAgeAndGenderService(port, factory.getValidator(), FIXED_CLOCK);
    }
  }

  @Test
  @DisplayName("execute() convierte el rango de edad en fechas de nacimiento")
  void shouldConvertAgesToBirthDates() {
    final Map<String, String> filters = new LinkedHashMap<>();
    filters.put("Edad minima", "18");
    filters.put("Edad maxima", "30");
    filters.put("Sexo", "F");
    final QueryReport report =
        new QueryReport(
            CeaQuery.CANDIDATES_BY_AGE_AND_GENDER,
            filters,
            LocalDateTime.now(),
            List.of("A"),
            List.of());
    // 18 anos cumplidos: nacidos a mas tardar el 2008-12-03.
    // 30 anos cumplidos: nacidos desde el 1995-12-04 (al dia siguiente ya tendrian 31).
    when(port.findCandidatesByBirthDateAndGender(
            LocalDate.of(1995, 12, 4), LocalDate.of(2008, 12, 3), "F", filters))
        .thenReturn(report);

    assertSame(report, service.execute(new CandidatesByAgeAndGenderQuery(18, 30, "f")));
  }

  @Test
  @DisplayName("execute() rechaza un rango de edad invertido sin llamar al puerto")
  void shouldRejectInvertedRange() {
    final CandidatesByAgeAndGenderQuery query = new CandidatesByAgeAndGenderQuery(40, 18, "M");

    assertThrows(ConstraintViolationException.class, () -> service.execute(query));
    verify(port, never()).findCandidatesByBirthDateAndGender(any(), any(), anyString(), any());
  }
}
