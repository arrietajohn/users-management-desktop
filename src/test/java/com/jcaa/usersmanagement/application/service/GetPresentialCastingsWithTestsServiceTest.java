package com.jcaa.usersmanagement.application.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import static org.mockito.ArgumentMatchers.anyInt;

import com.jcaa.usersmanagement.application.port.out.FindPresentialCastingsWithTestsPort;
import com.jcaa.usersmanagement.application.service.dto.query.PresentialCastingsWithTestsQuery;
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

@DisplayName("GetPresentialCastingsWithTestsService")
@ExtendWith(MockitoExtension.class)
class GetPresentialCastingsWithTestsServiceTest {

  @Mock private FindPresentialCastingsWithTestsPort port;

  private GetPresentialCastingsWithTestsService service;

  @BeforeEach
  void setUp() {
    try (final ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
      service = new GetPresentialCastingsWithTestsService(port, factory.getValidator());
    }
  }

  @Test
  @DisplayName("execute() envia el minimo de pruebas al puerto")
  void shouldDelegateMinimumTests() {
    final QueryReport report =
        new QueryReport(
            CeaQuery.PRESENTIAL_CASTINGS_WITH_TESTS,
            Map.of(),
            LocalDateTime.now(),
            List.of("A"),
            List.of());
    when(port.findPresentialCastingsWithTests(2, Map.of("Minimo de pruebas", "2")))
        .thenReturn(report);

    assertSame(report, service.execute(new PresentialCastingsWithTestsQuery(2)));
  }

  @Test
  @DisplayName("execute() rechaza un minimo de pruebas menor que 1")
  void shouldRejectZeroTests() {
    final PresentialCastingsWithTestsQuery query = new PresentialCastingsWithTestsQuery(0);

    assertThrows(ConstraintViolationException.class, () -> service.execute(query));
    verify(port, never()).findPresentialCastingsWithTests(anyInt(), any());
  }
}
