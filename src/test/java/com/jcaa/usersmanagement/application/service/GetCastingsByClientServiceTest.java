package com.jcaa.usersmanagement.application.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.jcaa.usersmanagement.application.port.out.FindCastingsByClientPort;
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

@DisplayName("GetCastingsByClientService")
@ExtendWith(MockitoExtension.class)
class GetCastingsByClientServiceTest {

  @Mock private FindCastingsByClientPort port;

  private GetCastingsByClientService service;

  @BeforeEach
  void setUp() {
    try (final ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
      service = new GetCastingsByClientService(port, factory.getValidator());
    }
  }

  @Test
  @DisplayName("execute() consulta el puerto con el codigo normalizado y el filtro")
  void shouldDelegateToPort() {
    final QueryReport report =
        new QueryReport(
            CeaQuery.CASTINGS_BY_CLIENT, Map.of(), LocalDateTime.now(), List.of("A"), List.of());
    when(port.findCastingsByClient(
            new ClientCode("CLI101"), Map.of("Codigo del cliente", "CLI101")))
        .thenReturn(report);

    assertSame(report, service.execute(new ClientReportQuery(" CLI101 ")));
  }

  @Test
  @DisplayName("execute() rechaza un codigo vacio sin llamar al puerto")
  void shouldRejectBlankCode() {
    final ClientReportQuery query = new ClientReportQuery(" ");

    assertThrows(ConstraintViolationException.class, () -> service.execute(query));
    verify(port, never()).findCastingsByClient(any(), any());
  }
}
