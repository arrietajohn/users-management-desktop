package com.jcaa.usersmanagement.infrastructure.adapter.persistence.repository;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

import com.jcaa.usersmanagement.domain.enums.CeaQuery;
import com.jcaa.usersmanagement.domain.model.QueryReport;
import com.jcaa.usersmanagement.domain.valueobject.ClientCode;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.exception.PersistenceException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** La conexion JDBC se simula con Mockito: no se requiere una base de datos real. */
@DisplayName("CeaQueryRepositoryJdbc")
@ExtendWith(MockitoExtension.class)
class CeaQueryRepositoryJdbcTest {

  private static final Clock CLOCK =
      Clock.fixed(LocalDateTime.of(2026, 12, 3, 9, 0).toInstant(ZoneOffset.UTC), ZoneOffset.UTC);
  private static final Map<String, String> FILTERS = Map.of("Filtro", "valor");

  @Mock private Connection connection;
  @Mock private PreparedStatement statement;
  @Mock private ResultSet resultSet;

  private CeaQueryRepositoryJdbc repository;

  @BeforeEach
  void setUp() {
    repository = new CeaQueryRepositoryJdbc(connection, CLOCK);
  }

  private void stubQueryWithOneRow() throws SQLException {
    when(connection.prepareStatement(anyString())).thenReturn(statement);
    when(statement.executeQuery()).thenReturn(resultSet);
    when(resultSet.next()).thenReturn(true, false);
  }

  @Test
  @DisplayName("consulta 1 retorna los castings del cliente con el costo en dos decimales")
  void shouldFindCastingsByClient() throws SQLException {
    stubQueryWithOneRow();
    when(resultSet.getString("codigo_casting")).thenReturn("LAB07");
    when(resultSet.getString("nombre")).thenReturn("ABC Moda Infantil");
    when(resultSet.getDate("fecha_contratacion")).thenReturn(Date.valueOf("2025-03-03"));
    when(resultSet.getString("modalidad")).thenReturn("PRESENCIAL");
    when(resultSet.getBigDecimal("costo")).thenReturn(new BigDecimal("2200000"));
    when(resultSet.getString("cliente")).thenReturn("Vogue Andino S.A.S");

    final QueryReport report =
        repository.findCastingsByClient(new ClientCode("CLI101"), FILTERS);

    verify(statement).setString(1, "CLI101");
    assertEquals(CeaQuery.CASTINGS_BY_CLIENT, report.getQuery());
    assertEquals(FILTERS, report.getFilters());
    assertEquals(LocalDateTime.of(2026, 12, 3, 9, 0), report.getGeneratedAt());
    assertEquals(
        List.of(
            "LAB07",
            "ABC Moda Infantil",
            "2025-03-03",
            "PRESENCIAL",
            "2200000.00",
            "Vogue Andino S.A.S"),
        report.getRows().get(0));
  }

  @Test
  @DisplayName("consulta 2 filtra por fechas y sexo y calcula la edad")
  void shouldFindCandidatesByBirthDateAndGender() throws SQLException {
    stubQueryWithOneRow();
    when(resultSet.getString("codigo_candidato")).thenReturn("CAN105");
    when(resultSet.getString("nombre")).thenReturn("Valentina Rojas");
    when(resultSet.getDate("fecha_nacimiento")).thenReturn(Date.valueOf("2002-04-30"));
    when(resultSet.getString("sexo")).thenReturn("F");
    when(resultSet.getString("especialidad")).thenReturn("MODELO");
    when(resultSet.getString("experiencia_previa")).thenReturn(null);

    final QueryReport report =
        repository.findCandidatesByBirthDateAndGender(
            LocalDate.of(1995, 12, 4), LocalDate.of(2008, 12, 3), "F", FILTERS);

    verify(statement).setDate(1, Date.valueOf("1995-12-04"));
    verify(statement).setDate(2, Date.valueOf("2008-12-03"));
    verify(statement).setString(3, "F");
    assertEquals(
        List.of("CAN105", "Valentina Rojas", "2002-04-30", "24", "F", "MODELO", ""),
        report.getRows().get(0));
  }

  @Test
  @DisplayName("consulta 3 retorna la agregacion del cliente")
  void shouldGetClientProfitability() throws SQLException {
    stubQueryWithOneRow();
    when(resultSet.getString("codigo")).thenReturn("CLI106");
    when(resultSet.getString("nombre")).thenReturn("Mangle Producciones");
    when(resultSet.getString("tipo_actividad")).thenReturn("PUBLICIDAD_CINE");
    when(resultSet.getLong("total_castings")).thenReturn(23L);
    when(resultSet.getBigDecimal("ingreso_total")).thenReturn(new BigDecimal("74150000.00"));
    when(resultSet.getBigDecimal("costo_promedio"))
        .thenReturn(new BigDecimal("3223913.043478260870"));
    when(resultSet.getBigDecimal("casting_mayor")).thenReturn(new BigDecimal("12500000.00"));

    final QueryReport report =
        repository.getClientProfitability(new ClientCode("CLI106"), FILTERS);

    assertEquals(
        List.of(
            "CLI106",
            "Mangle Producciones",
            "PUBLICIDAD_CINE",
            "23",
            "74150000.00",
            "3223913.04",
            "12500000.00"),
        report.getRows().get(0));
  }

  @Test
  @DisplayName("consulta 4 muestra Si o No en la columna seleccionado")
  void shouldFindCandidatePerformance() throws SQLException {
    stubQueryWithOneRow();
    when(resultSet.getString("codigo_casting")).thenReturn("CAS101");
    when(resultSet.getString("casting")).thenReturn("Coleccion Primavera Andina");
    when(resultSet.getInt("fase")).thenReturn(1);
    when(resultSet.getInt("numero_prueba")).thenReturn(2);
    when(resultSet.getDate("fecha")).thenReturn(Date.valueOf("2025-02-16"));
    when(resultSet.getString("resultado")).thenReturn("APROBADO");
    when(resultSet.getBoolean("seleccionado")).thenReturn(true);

    final QueryReport report = repository.findCandidatePerformance("CAN104", FILTERS);

    verify(statement).setString(1, "CAN104");
    assertEquals(
        List.of("CAS101", "Coleccion Primavera Andina", "1", "2", "2025-02-16", "APROBADO", "Si"),
        report.getRows().get(0));
  }

  @Test
  @DisplayName("consulta 5 envia el minimo de pruebas al HAVING")
  void shouldFindPresentialCastingsWithTests() throws SQLException {
    stubQueryWithOneRow();
    when(resultSet.getString("codigo_casting")).thenReturn("CAS101");
    when(resultSet.getString("nombre")).thenReturn("Coleccion Primavera Andina");
    when(resultSet.getString("ubicacion")).thenReturn("Cl 45 #12-30, Bogota");
    when(resultSet.getString("agente")).thenReturn("Natalia Bermudez");
    when(resultSet.getLong("fases")).thenReturn(2L);
    when(resultSet.getLong("pruebas")).thenReturn(3L);

    final QueryReport report = repository.findPresentialCastingsWithTests(1, FILTERS);

    verify(statement).setInt(1, 1);
    assertEquals(1, report.getRowCount());
    assertEquals("3", report.getRows().get(0).get(5));
  }

  @Test
  @DisplayName("una consulta sin filas retorna un reporte vacio")
  void shouldReturnEmptyReport() throws SQLException {
    when(connection.prepareStatement(anyString())).thenReturn(statement);
    when(statement.executeQuery()).thenReturn(resultSet);
    when(resultSet.next()).thenReturn(false);

    assertTrue(repository.findCandidatePerformance("CAN999", FILTERS).isEmpty());
  }

  @Test
  @DisplayName("un error de SQL se convierte en PersistenceException con el nombre de la consulta")
  void shouldWrapSqlException() throws SQLException {
    when(connection.prepareStatement(anyString())).thenThrow(new SQLException("timeout"));
    final ClientCode code = new ClientCode("CLI101");

    final PersistenceException exception =
        assertThrows(
            PersistenceException.class, () -> repository.getClientProfitability(code, FILTERS));
    assertTrue(exception.getMessage().contains(CeaQuery.CLIENT_PROFITABILITY.getTitle()));
    assertThrows(
        PersistenceException.class, () -> repository.findCastingsByClient(code, FILTERS));
    assertThrows(
        PersistenceException.class,
        () ->
            repository.findCandidatesByBirthDateAndGender(
                LocalDate.now(CLOCK), LocalDate.now(CLOCK), "F", FILTERS));
    assertThrows(
        PersistenceException.class, () -> repository.findCandidatePerformance("CAN1", FILTERS));
    assertThrows(
        PersistenceException.class, () -> repository.findPresentialCastingsWithTests(1, FILTERS));
  }
}
