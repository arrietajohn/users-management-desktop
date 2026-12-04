package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.jcaa.usersmanagement.application.port.in.ExportQueryReportUseCase;
import com.jcaa.usersmanagement.application.port.in.FilterCandidatesByAgeAndGenderUseCase;
import com.jcaa.usersmanagement.application.port.in.GetCandidatePerformanceUseCase;
import com.jcaa.usersmanagement.application.port.in.GetCastingsByClientUseCase;
import com.jcaa.usersmanagement.application.port.in.GetClientProfitabilityUseCase;
import com.jcaa.usersmanagement.application.port.in.GetPresentialCastingsWithTestsUseCase;
import com.jcaa.usersmanagement.application.service.dto.query.CandidatePerformanceQuery;
import com.jcaa.usersmanagement.application.service.dto.query.CandidatesByAgeAndGenderQuery;
import com.jcaa.usersmanagement.application.service.dto.query.ClientReportQuery;
import com.jcaa.usersmanagement.application.service.dto.query.PresentialCastingsWithTestsQuery;
import com.jcaa.usersmanagement.domain.enums.CeaQuery;
import com.jcaa.usersmanagement.domain.enums.ExportFormat;
import com.jcaa.usersmanagement.domain.model.ExportedReport;
import com.jcaa.usersmanagement.domain.model.QueryReport;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@DisplayName("CeaQueryController")
@ExtendWith(MockitoExtension.class)
class CeaQueryControllerTest {

  private static final QueryReport REPORT =
      new QueryReport(
          CeaQuery.CASTINGS_BY_CLIENT, Map.of(), LocalDateTime.now(), List.of("A"), List.of());

  @Mock private GetCastingsByClientUseCase castingsByClient;
  @Mock private FilterCandidatesByAgeAndGenderUseCase candidatesByAgeAndGender;
  @Mock private GetClientProfitabilityUseCase clientProfitability;
  @Mock private GetCandidatePerformanceUseCase candidatePerformance;
  @Mock private GetPresentialCastingsWithTestsUseCase presentialCastings;
  @Mock private ExportQueryReportUseCase exportQueryReport;

  private CeaQueryController controller;

  @BeforeEach
  void setUp() {
    controller =
        new CeaQueryController(
            castingsByClient,
            candidatesByAgeAndGender,
            clientProfitability,
            candidatePerformance,
            presentialCastings,
            exportQueryReport);
  }

  @Test
  @DisplayName("cada metodo arma el filtro correcto y delega en su caso de uso")
  void shouldDelegateEachQueryToItsUseCase() {
    when(castingsByClient.execute(new ClientReportQuery("CLI101"))).thenReturn(REPORT);
    when(candidatesByAgeAndGender.execute(new CandidatesByAgeAndGenderQuery(18, 30, "F")))
        .thenReturn(REPORT);
    when(clientProfitability.execute(new ClientReportQuery("CLI106"))).thenReturn(REPORT);
    when(candidatePerformance.execute(new CandidatePerformanceQuery("CAN104")))
        .thenReturn(REPORT);
    when(presentialCastings.execute(new PresentialCastingsWithTestsQuery(1))).thenReturn(REPORT);

    assertSame(REPORT, controller.castingsByClient("CLI101"));
    assertSame(REPORT, controller.candidatesByAgeAndGender(18, 30, "F"));
    assertSame(REPORT, controller.clientProfitability("CLI106"));
    assertSame(REPORT, controller.candidatePerformance("CAN104"));
    assertSame(REPORT, controller.presentialCastingsWithTests(1));
  }

  @Test
  @DisplayName("export delega en el caso de uso de exportacion")
  void shouldDelegateExport() {
    final ExportedReport exported =
        new ExportedReport(
            CeaQuery.CASTINGS_BY_CLIENT, ExportFormat.JSON, "exports/a.json", 0, LocalDateTime.now());
    when(exportQueryReport.execute(REPORT, ExportFormat.JSON)).thenReturn(exported);

    assertSame(exported, controller.export(REPORT, ExportFormat.JSON));
  }
}
