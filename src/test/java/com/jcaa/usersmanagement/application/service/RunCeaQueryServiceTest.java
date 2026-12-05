package com.jcaa.usersmanagement.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.jcaa.usersmanagement.application.port.out.CeaQueryPort;
import com.jcaa.usersmanagement.application.service.dto.command.RunCeaQueryCommand;
import com.jcaa.usersmanagement.domain.enums.CeaQuery;
import com.jcaa.usersmanagement.domain.exception.InvalidQueryParameterException;
import com.jcaa.usersmanagement.domain.model.QueryResultModel;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@DisplayName("RunCeaQueryService")
@ExtendWith(MockitoExtension.class)
class RunCeaQueryServiceTest {

  @Mock private CeaQueryPort port;
  @InjectMocks private RunCeaQueryService service;

  private static QueryResultModel result() {
    return new QueryResultModel("q", "f", List.of("a"), List.of(List.of("1")), LocalDateTime.now());
  }

  @Test
  @DisplayName("consulta con filtro de comuna: quita espacios y llama al puerto")
  void communeQueryDelegatesTrimmedParameter() {
    final QueryResultModel expected = result();
    when(port.findVotesByCandidateInCommune("Concepción")).thenReturn(expected);

    final QueryResultModel actual =
        service.execute(new RunCeaQueryCommand(CeaQuery.VOTES_BY_CANDIDATE_IN_COMMUNE, "  Concepción "));

    assertSame(expected, actual);
  }

  @Test
  @DisplayName("consulta sin filtro (participacion por comuna)")
  void queryWithoutParameter() {
    when(port.findTurnoutByCommune()).thenReturn(result());

    service.execute(new RunCeaQueryCommand(CeaQuery.TURNOUT_BY_COMMUNE, null));

    verify(port).findTurnoutByCommune();
  }

  @Test
  @DisplayName("id de mesa se convierte a numero")
  void tableIdIsParsed() {
    when(port.findCountResultsByTable(1)).thenReturn(result());

    service.execute(new RunCeaQueryCommand(CeaQuery.COUNT_RESULTS_BY_TABLE, "1"));

    verify(port).findCountResultsByTable(1);
  }

  @Test
  @DisplayName("los demas filtros llegan al metodo correcto del puerto")
  void otherQueriesDelegate() {
    when(port.findVotersByTableInCommune("Talcahuano")).thenReturn(result());
    when(port.findTableOfficersBySite("Escuela Lautaro")).thenReturn(result());

    service.execute(new RunCeaQueryCommand(CeaQuery.VOTERS_BY_TABLE_IN_COMMUNE, "Talcahuano"));
    service.execute(new RunCeaQueryCommand(CeaQuery.TABLE_OFFICERS_BY_SITE, "Escuela Lautaro"));

    verify(port).findVotersByTableInCommune("Talcahuano");
    verify(port).findTableOfficersBySite("Escuela Lautaro");
  }

  @Test
  @DisplayName("filtro vacio en una consulta que lo exige lanza excepcion y no consulta la base")
  void blankRequiredParameterFails() {
    final InvalidQueryParameterException ex =
        assertThrows(
            InvalidQueryParameterException.class,
            () -> service.execute(new RunCeaQueryCommand(CeaQuery.VOTERS_BY_TABLE_IN_COMMUNE, "  ")));

    assertEquals("Debe indicar el filtro: Comuna.", ex.getMessage());
    verifyNoInteractions(port);
  }

  @Test
  @DisplayName("id de mesa no numerico o negativo es rechazado")
  void invalidTableId() {
    assertThrows(
        InvalidQueryParameterException.class,
        () -> service.execute(new RunCeaQueryCommand(CeaQuery.COUNT_RESULTS_BY_TABLE, "abc")));
    assertThrows(
        InvalidQueryParameterException.class,
        () -> service.execute(new RunCeaQueryCommand(CeaQuery.COUNT_RESULTS_BY_TABLE, "-3")));
    verifyNoInteractions(port);
  }

  @Test
  @DisplayName("CeaQuery.fromMenuNumber encuentra la consulta o devuelve vacio")
  void fromMenuNumber() {
    assertEquals(CeaQuery.TURNOUT_BY_COMMUNE, CeaQuery.fromMenuNumber(3).orElseThrow());
    assertEquals(true, CeaQuery.fromMenuNumber(99).isEmpty());
  }
}
