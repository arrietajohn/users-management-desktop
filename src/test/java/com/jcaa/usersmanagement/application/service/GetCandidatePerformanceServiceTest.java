package com.jcaa.usersmanagement.application.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.jcaa.usersmanagement.application.port.out.FindCandidatePerformancePort;
import com.jcaa.usersmanagement.application.service.dto.query.CandidatePerformanceQuery;
import com.jcaa.usersmanagement.domain.enums.CeaQuery;
import com.jcaa.usersmanagement.domain.model.QueryReport;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validation;
import jakarta.validation.ValidatorFactory;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@DisplayName("GetCandidatePerformanceService")
@ExtendWith(MockitoExtension.class)
class GetCandidatePerformanceServiceTest {

  @Mock private FindCandidatePerformancePort port;

  private GetCandidatePerformanceService service;

  @BeforeEach
  void setUp() {
    try (final ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
      service = new GetCandidatePerformanceService(port, factory.getValidator());
    }
  }

  @Test
  @DisplayName("execute() normaliza el codigo del candidato a mayusculas")
  void shouldNormalizeCandidateCode() {
    final QueryReport report =
        new QueryReport(
            CeaQuery.CANDIDATE_PERFORMANCE, Map.of(), LocalDateTime.now(), List.of("A"), List.of());
    when(port.findCandidatePerformance("CAN104", Map.of("Codigo del candidato", "CAN104")))
        .thenReturn(report);

    assertSame(report, service.execute(new CandidatePerformanceQuery(" can104 ")));
  }

  @Test
  @DisplayName("execute() rechaza un codigo vacio")
  void shouldRejectBlankCode() {
    final CandidatePerformanceQuery query = new CandidatePerformanceQuery("");

    assertThrows(ConstraintViolationException.class, () -> service.execute(query));
    verify(port, never()).findCandidatePerformance(any(), any());
  }
}
