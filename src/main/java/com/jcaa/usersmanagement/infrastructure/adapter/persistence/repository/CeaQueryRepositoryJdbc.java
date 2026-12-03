package com.jcaa.usersmanagement.infrastructure.adapter.persistence.repository;

import com.jcaa.usersmanagement.application.port.out.FindCandidatePerformancePort;
import com.jcaa.usersmanagement.application.port.out.FindCandidatesByBirthDateAndGenderPort;
import com.jcaa.usersmanagement.application.port.out.FindCastingsByClientPort;
import com.jcaa.usersmanagement.application.port.out.FindPresentialCastingsWithTestsPort;
import com.jcaa.usersmanagement.application.port.out.GetClientProfitabilityPort;
import com.jcaa.usersmanagement.domain.enums.CeaQuery;
import com.jcaa.usersmanagement.domain.model.QueryReport;
import com.jcaa.usersmanagement.domain.valueobject.ClientCode;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.exception.PersistenceException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;

/**
 * Adaptador de salida JDBC para las 5 consultas del CEA (Agencia de Castings).
 *
 * <p>Usa JDBC puro con {@link PreparedStatement} para todos los valores que escribe el usuario. El
 * SQL es estandar (JOIN, GROUP BY, HAVING, COUNT, SUM, AVG), por eso funciona igual en PostgreSQL
 * (local o Supabase) y en SQL Server.
 */
@RequiredArgsConstructor
public final class CeaQueryRepositoryJdbc
    implements FindCastingsByClientPort,
        FindCandidatesByBirthDateAndGenderPort,
        GetClientProfitabilityPort,
        FindCandidatePerformancePort,
        FindPresentialCastingsWithTestsPort {

  // Consulta 1: cruce CASTING - CLIENTE filtrado por el codigo del cliente.
  private static final String SQL_CASTINGS_BY_CLIENT =
      "SELECT c.codigo_casting, c.nombre, c.fecha_contratacion, c.modalidad, c.costo, "
          + "cl.nombre AS cliente "
          + "FROM casting c "
          + "JOIN cliente cl ON cl.codigo = c.codigo_cliente "
          + "WHERE c.codigo_cliente = ? "
          + "ORDER BY c.fecha_contratacion, c.codigo_casting";

  // Consulta 2: cruce CANDIDATO - PERFIL_CANDIDATO filtrado por fechas de nacimiento y sexo.
  private static final String SQL_CANDIDATES_BY_BIRTH_DATE_AND_GENDER =
      "SELECT ca.codigo_candidato, ca.nombre, ca.fecha_nacimiento, pc.sexo, pc.especialidad, "
          + "pc.experiencia_previa "
          + "FROM candidato ca "
          + "JOIN perfil_candidato pc ON pc.codigo_candidato = ca.codigo_candidato "
          + "WHERE ca.fecha_nacimiento BETWEEN ? AND ? "
          + "AND pc.sexo = ? "
          + "ORDER BY ca.fecha_nacimiento DESC, ca.codigo_candidato";

  // Consulta 3: agregacion (COUNT, SUM, AVG, MAX) de los castings de un cliente.
  private static final String SQL_CLIENT_PROFITABILITY =
      "SELECT cl.codigo, cl.nombre, cl.tipo_actividad, "
          + "COUNT(c.codigo_casting) AS total_castings, "
          + "COALESCE(SUM(c.costo), 0) AS ingreso_total, "
          + "COALESCE(AVG(c.costo), 0) AS costo_promedio, "
          + "COALESCE(MAX(c.costo), 0) AS casting_mayor "
          + "FROM cliente cl "
          + "LEFT JOIN casting c ON c.codigo_cliente = cl.codigo "
          + "WHERE cl.codigo = ? "
          + "GROUP BY cl.codigo, cl.nombre, cl.tipo_actividad";

  // Consulta 4: cruce RESULTADO_PRUEBA - PRUEBA - FASE - CASTING de un candidato.
  private static final String SQL_CANDIDATE_PERFORMANCE =
      "SELECT f.codigo_casting, ca.nombre AS casting, f.numero_identificacion AS fase, "
          + "p.numero_prueba, p.fecha, r.resultado, r.seleccionado "
          + "FROM resultado_prueba r "
          + "JOIN prueba p ON p.id_prueba = r.id_prueba "
          + "JOIN fase f ON f.id_fase = p.id_fase "
          + "JOIN casting ca ON ca.codigo_casting = f.codigo_casting "
          + "WHERE r.codigo_candidato = ? "
          + "ORDER BY p.fecha, f.codigo_casting, p.numero_prueba";

  // Consulta 5: castings presenciales con su agente, fases y pruebas (COUNT + HAVING).
  private static final String SQL_PRESENTIAL_CASTINGS_WITH_TESTS =
      "SELECT c.codigo_casting, c.nombre, cp.ubicacion, ag.nombre AS agente, "
          + "COUNT(DISTINCT f.id_fase) AS fases, COUNT(p.id_prueba) AS pruebas "
          + "FROM casting_presencial cp "
          + "JOIN casting c ON c.codigo_casting = cp.codigo_casting "
          + "JOIN agente_casting ag ON ag.num_empleado = cp.num_empleado "
          + "JOIN fase f ON f.codigo_casting = cp.codigo_casting "
          + "JOIN prueba p ON p.id_fase = f.id_fase "
          + "GROUP BY c.codigo_casting, c.nombre, cp.ubicacion, ag.nombre "
          + "HAVING COUNT(p.id_prueba) >= ? "
          + "ORDER BY pruebas DESC, c.codigo_casting";

  private final Connection connection;
  private final Clock clock;

  @Override
  public QueryReport findCastingsByClient(
      final ClientCode clientCode, final Map<String, String> filters) {
    final CeaQuery query = CeaQuery.CASTINGS_BY_CLIENT;
    final List<List<String>> rows = new ArrayList<>();
    try (PreparedStatement statement = connection.prepareStatement(SQL_CASTINGS_BY_CLIENT)) {
      statement.setString(1, clientCode.value());
      try (ResultSet resultSet = statement.executeQuery()) {
        while (resultSet.next()) {
          rows.add(
              Arrays.asList(
                  resultSet.getString("codigo_casting"),
                  resultSet.getString("nombre"),
                  formatDate(resultSet.getDate("fecha_contratacion")),
                  resultSet.getString("modalidad"),
                  formatMoney(resultSet.getBigDecimal("costo")),
                  resultSet.getString("cliente")));
        }
      }
    } catch (final SQLException exception) {
      throw PersistenceException.becauseQueryFailed(query.getTitle(), exception);
    }
    return buildReport(
        query,
        filters,
        List.of("Codigo casting", "Nombre", "Fecha contratacion", "Modalidad", "Costo", "Cliente"),
        rows);
  }

  @Override
  public QueryReport findCandidatesByBirthDateAndGender(
      final LocalDate bornFrom,
      final LocalDate bornTo,
      final String gender,
      final Map<String, String> filters) {
    final CeaQuery query = CeaQuery.CANDIDATES_BY_AGE_AND_GENDER;
    final LocalDate today = LocalDate.now(clock);
    final List<List<String>> rows = new ArrayList<>();
    try (PreparedStatement statement =
        connection.prepareStatement(SQL_CANDIDATES_BY_BIRTH_DATE_AND_GENDER)) {
      statement.setDate(1, Date.valueOf(bornFrom));
      statement.setDate(2, Date.valueOf(bornTo));
      statement.setString(3, gender);
      try (ResultSet resultSet = statement.executeQuery()) {
        while (resultSet.next()) {
          final LocalDate birthDate = resultSet.getDate("fecha_nacimiento").toLocalDate();
          rows.add(
              Arrays.asList(
                  resultSet.getString("codigo_candidato"),
                  resultSet.getString("nombre"),
                  birthDate.toString(),
                  String.valueOf(Period.between(birthDate, today).getYears()),
                  resultSet.getString("sexo"),
                  nullToEmpty(resultSet.getString("especialidad")),
                  nullToEmpty(resultSet.getString("experiencia_previa"))));
        }
      }
    } catch (final SQLException exception) {
      throw PersistenceException.becauseQueryFailed(query.getTitle(), exception);
    }
    return buildReport(
        query,
        filters,
        List.of(
            "Codigo candidato",
            "Nombre",
            "Fecha nacimiento",
            "Edad",
            "Sexo",
            "Especialidad",
            "Experiencia previa"),
        rows);
  }

  @Override
  public QueryReport getClientProfitability(
      final ClientCode clientCode, final Map<String, String> filters) {
    final CeaQuery query = CeaQuery.CLIENT_PROFITABILITY;
    final List<List<String>> rows = new ArrayList<>();
    try (PreparedStatement statement = connection.prepareStatement(SQL_CLIENT_PROFITABILITY)) {
      statement.setString(1, clientCode.value());
      try (ResultSet resultSet = statement.executeQuery()) {
        while (resultSet.next()) {
          rows.add(
              Arrays.asList(
                  resultSet.getString("codigo"),
                  resultSet.getString("nombre"),
                  resultSet.getString("tipo_actividad"),
                  String.valueOf(resultSet.getLong("total_castings")),
                  formatMoney(resultSet.getBigDecimal("ingreso_total")),
                  formatMoney(resultSet.getBigDecimal("costo_promedio")),
                  formatMoney(resultSet.getBigDecimal("casting_mayor"))));
        }
      }
    } catch (final SQLException exception) {
      throw PersistenceException.becauseQueryFailed(query.getTitle(), exception);
    }
    return buildReport(
        query,
        filters,
        List.of(
            "Codigo cliente",
            "Nombre",
            "Tipo actividad",
            "Total castings",
            "Ingreso total",
            "Costo promedio",
            "Casting de mayor valor"),
        rows);
  }

  @Override
  public QueryReport findCandidatePerformance(
      final String candidateCode, final Map<String, String> filters) {
    final CeaQuery query = CeaQuery.CANDIDATE_PERFORMANCE;
    final List<List<String>> rows = new ArrayList<>();
    try (PreparedStatement statement = connection.prepareStatement(SQL_CANDIDATE_PERFORMANCE)) {
      statement.setString(1, candidateCode);
      try (ResultSet resultSet = statement.executeQuery()) {
        while (resultSet.next()) {
          rows.add(
              Arrays.asList(
                  resultSet.getString("codigo_casting"),
                  resultSet.getString("casting"),
                  String.valueOf(resultSet.getInt("fase")),
                  String.valueOf(resultSet.getInt("numero_prueba")),
                  formatDate(resultSet.getDate("fecha")),
                  resultSet.getString("resultado"),
                  resultSet.getBoolean("seleccionado") ? "Si" : "No"));
        }
      }
    } catch (final SQLException exception) {
      throw PersistenceException.becauseQueryFailed(query.getTitle(), exception);
    }
    return buildReport(
        query,
        filters,
        List.of(
            "Codigo casting", "Casting", "Fase", "Prueba", "Fecha", "Resultado", "Seleccionado"),
        rows);
  }

  @Override
  public QueryReport findPresentialCastingsWithTests(
      final int minimumTests, final Map<String, String> filters) {
    final CeaQuery query = CeaQuery.PRESENTIAL_CASTINGS_WITH_TESTS;
    final List<List<String>> rows = new ArrayList<>();
    try (PreparedStatement statement =
        connection.prepareStatement(SQL_PRESENTIAL_CASTINGS_WITH_TESTS)) {
      statement.setInt(1, minimumTests);
      try (ResultSet resultSet = statement.executeQuery()) {
        while (resultSet.next()) {
          rows.add(
              Arrays.asList(
                  resultSet.getString("codigo_casting"),
                  resultSet.getString("nombre"),
                  resultSet.getString("ubicacion"),
                  resultSet.getString("agente"),
                  String.valueOf(resultSet.getLong("fases")),
                  String.valueOf(resultSet.getLong("pruebas"))));
        }
      }
    } catch (final SQLException exception) {
      throw PersistenceException.becauseQueryFailed(query.getTitle(), exception);
    }
    return buildReport(
        query,
        filters,
        List.of("Codigo casting", "Nombre", "Ubicacion", "Agente", "Fases", "Pruebas"),
        rows);
  }

  private QueryReport buildReport(
      final CeaQuery query,
      final Map<String, String> filters,
      final List<String> columns,
      final List<List<String>> rows) {
    return new QueryReport(query, filters, LocalDateTime.now(clock), columns, rows);
  }

  private static String formatMoney(final BigDecimal value) {
    return value == null ? "" : value.setScale(2, RoundingMode.HALF_UP).toPlainString();
  }

  private static String formatDate(final Date value) {
    return value == null ? "" : value.toLocalDate().toString();
  }

  private static String nullToEmpty(final String value) {
    return value == null ? "" : value;
  }
}
