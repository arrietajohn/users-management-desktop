package com.jcaa.usersmanagement.application.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.jcaa.usersmanagement.application.port.out.GetClientProfitabilityPort;
import com.jcaa.usersmanagement.application.service.dto.query.ClientReportQuery;
import com.jcaa.usersmanagement.domain.enums.CeaQuery;
import com.jcaa.usersmanagement.domain.model.QueryReport;
import com.jcaa.usersmanagement.domain.valueobject.ClientCode;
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

@DisplayName("GetClientProfitabilityService")
@ExtendWith(MockitoExtension.class)
class GetClientProfitabilityServiceTest {

  @Mock private GetClientProfitabilityPort port;

  private GetClientProfitabilityService service;

  @BeforeEach
  void setUp() {
    try (final ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
      service = new GetClientProfitabilityService(port, factory.getValidator());
    }
  }

  @Test
  @DisplayName("execute() consulta la agregacion del cliente indicado")
  void shouldDelegateToPort() {
    final QueryReport report =
        new QueryReport(
            CeaQuery.CLIENT_PROFITABILITY, Map.of(), LocalDateTime.now(), List.of("A"), List.of());
    when(port.getClientProfitability(
            new ClientCode("CLI106"), Map.of("Codigo del cliente", "CLI106")))
        .thenReturn(report);

    assertSame(report, service.execute(new ClientReportQuery("CLI106")));
  }

  @Test
  @DisplayName("execute() rechaza un codigo de mas de 10 caracteres")
  void shouldRejectTooLongCode() {
    final ClientReportQuery query = new ClientReportQuery("CLIENTE-MUY-LARGO");

    assertThrows(ConstraintViolationException.class, () -> service.execute(query));
    verify(port, never()).getClientProfitability(any(), any());
  }
}
