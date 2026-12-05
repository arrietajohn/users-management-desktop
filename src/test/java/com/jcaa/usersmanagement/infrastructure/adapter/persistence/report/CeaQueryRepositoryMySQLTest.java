package com.jcaa.usersmanagement.infrastructure.adapter.persistence.report;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.jcaa.usersmanagement.domain.exception.ReportDataUnavailableException;
import com.jcaa.usersmanagement.domain.model.QueryResultModel;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.config.DatabaseConfig;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@DisplayName("CeaQueryRepositoryMySQL")
@ExtendWith(MockitoExtension.class)
class CeaQueryRepositoryMySQLTest {

  @Mock private Connection connection;
  @Mock private PreparedStatement statement;
  @Mock private ResultSet resultSet;
  @Mock private ResultSetMetaData meta;

  private void givenOneRow() throws SQLException {
    when(connection.prepareStatement(anyString())).thenReturn(statement);
    when(statement.executeQuery()).thenReturn(resultSet);
    when(resultSet.getMetaData()).thenReturn(meta);
    when(meta.getColumnCount()).thenReturn(3);
    when(meta.getColumnLabel(1)).thenReturn("Candidato");
    when(meta.getColumnLabel(2)).thenReturn("Partido");
    when(meta.getColumnLabel(3)).thenReturn("Votos");
    when(resultSet.next()).thenReturn(true, false);
    when(resultSet.getObject(1)).thenReturn("Carolina Paz Fuentes Morales");
    when(resultSet.getObject(2)).thenReturn("FSP");
    when(resultSet.getObject(3)).thenReturn(new BigDecimal("377"));
  }

  @Test
  @DisplayName("envia la comuna con PreparedStatement y arma el resultado con las etiquetas")
  void bindsParameterAndMapsRows() throws SQLException {
    givenOneRow();
    final CeaQueryRepositoryMySQL repository = new CeaQueryRepositoryMySQL(() -> connection);

    final QueryResultModel result = repository.findVotesByCandidateInCommune("Concepción");

    verify(connection).prepareStatement(CeaQueryRepositoryMySQL.SQL_VOTES_BY_CANDIDATE);
    verify(statement).setString(1, "Concepción");
    assertEquals(3, result.getColumns().size());
    assertEquals("Votos", result.getColumns().get(2));
    assertEquals("377", result.getRows().get(0).get(2));
    assertEquals(1, result.rowCount());
    assertTrue(result.getQueryName().startsWith("Consulta 12"));
    verify(connection).close();
  }

  @Test
  @DisplayName("el id de mesa se envia tres veces (candidatos, nulos y blancos)")
  void bindsTableIdThreeTimes() throws SQLException {
    givenOneRow();
    final CeaQueryRepositoryMySQL repository = new CeaQueryRepositoryMySQL(() -> connection);

    repository.findCountResultsByTable(1);

    verify(statement).setInt(1, 1);
    verify(statement).setInt(2, 1);
    verify(statement).setInt(3, 1);
  }

  @Test
  @DisplayName("si la base no responde se lanza ReportDataUnavailableException")
  void connectionFailureIsTranslated() {
    final CeaQueryRepositoryMySQL repository =
        new CeaQueryRepositoryMySQL(() -> { throw new SQLException("Communications link failure"); });

    final ReportDataUnavailableException ex =
        assertThrows(ReportDataUnavailableException.class, repository::findTurnoutByCommune);

    assertTrue(ex.getMessage().contains("Communications link failure"));
  }

  @Test
  @DisplayName("la URL agrega los tiempos maximos de conexion")
  void urlHasTimeouts() {
    final DriverManagerConnectionProvider provider =
        new DriverManagerConnectionProvider(new DatabaseConfig("h", 3306, "bd", "u", "p"), 5000);

    assertTrue(provider.buildUrl().contains("connectTimeout=5000&socketTimeout=15000"));
  }
}
