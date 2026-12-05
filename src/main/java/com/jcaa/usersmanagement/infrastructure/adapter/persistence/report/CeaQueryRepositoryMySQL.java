package com.jcaa.usersmanagement.infrastructure.adapter.persistence.report;

import com.jcaa.usersmanagement.application.port.out.CeaQueryPort;
import com.jcaa.usersmanagement.domain.enums.CeaQuery;
import com.jcaa.usersmanagement.domain.exception.ReportDataUnavailableException;
import com.jcaa.usersmanagement.domain.model.QueryResultModel;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;

/**
 * Adaptador JDBC (sin ORM) de las consultas del CEA 23. Todo valor que escribe el usuario se envia
 * con PreparedStatement, nunca concatenado en el SQL.
 */
@RequiredArgsConstructor
public final class CeaQueryRepositoryMySQL implements CeaQueryPort {

  static final String SQL_VOTERS_BY_TABLE =
      """
      SELECT l.nombre AS `Local`, m.numero AS `Mesa`, m.tipo AS `Tipo`,
             m.votantes_registrados AS `Votantes registrados`, m.votos_emitidos AS `Votos emitidos`
      FROM mesa m
      JOIN local_votacion l ON l.local_id = m.local_id
      JOIN comuna co ON co.comuna_id = l.comuna_id
      WHERE co.nombre = ?
      ORDER BY l.nombre, m.numero""";

  static final String SQL_OFFICERS_BY_SITE =
      """
      SELECT m.numero AS `Mesa`, v.cargo AS `Cargo`, v.rut AS `RUT`, v.nombre_completo AS `Nombre`
      FROM vocal v
      JOIN mesa m ON m.mesa_id = v.mesa_id
      JOIN local_votacion l ON l.local_id = m.local_id
      WHERE l.nombre = ?
      ORDER BY m.numero, FIELD(v.cargo, 'PRESIDENTE', 'SECRETARIO', 'VOCAL')""";

  static final String SQL_TURNOUT_BY_COMMUNE =
      """
      SELECT co.nombre AS `Comuna`, SUM(m.votantes_registrados) AS `Registrados`,
             SUM(m.votos_emitidos) AS `Votaron`,
             ROUND(SUM(m.votos_emitidos) * 100 / SUM(m.votantes_registrados), 2) AS `Participacion %`
      FROM mesa m
      JOIN local_votacion l ON l.local_id = m.local_id
      JOIN comuna co ON co.comuna_id = l.comuna_id
      GROUP BY co.comuna_id, co.nombre
      ORDER BY 4 DESC""";

  static final String SQL_COUNT_BY_TABLE =
      """
      SELECT ca.nombre_completo AS `Opcion`, p.sigla AS `Partido`, e.votos AS `Votos`,
             ROUND(e.votos * 100 / m.votos_emitidos, 2) AS `% de emitidos`
      FROM escrutinio e
      JOIN candidato ca ON ca.candidato_id = e.candidato_id
      JOIN partido p ON p.partido_id = ca.partido_id
      JOIN mesa m ON m.mesa_id = e.mesa_id
      WHERE e.mesa_id = ?
      UNION ALL
      SELECT 'Votos nulos', '', votos_nulos, ROUND(votos_nulos * 100 / votos_emitidos, 2)
      FROM mesa WHERE mesa_id = ? AND escrutada
      UNION ALL
      SELECT 'Votos blancos', '', votos_blancos, ROUND(votos_blancos * 100 / votos_emitidos, 2)
      FROM mesa WHERE mesa_id = ? AND escrutada""";

  static final String SQL_VOTES_BY_CANDIDATE =
      """
      SELECT ca.nombre_completo AS `Candidato`, p.sigla AS `Partido`, SUM(e.votos) AS `Votos`
      FROM escrutinio e
      JOIN candidato ca ON ca.candidato_id = e.candidato_id
      JOIN partido p ON p.partido_id = ca.partido_id
      JOIN comuna co ON co.comuna_id = ca.comuna_id
      WHERE co.nombre = ?
      GROUP BY ca.candidato_id, ca.nombre_completo, p.sigla
      ORDER BY 3 DESC""";

  private final ConnectionProvider connectionProvider;

  @Override
  public QueryResultModel findVotersByTableInCommune(final String commune) {
    return run(CeaQuery.VOTERS_BY_TABLE_IN_COMMUNE, "Comuna: " + commune, SQL_VOTERS_BY_TABLE,
        statement -> statement.setString(1, commune));
  }

  @Override
  public QueryResultModel findTableOfficersBySite(final String siteName) {
    return run(CeaQuery.TABLE_OFFICERS_BY_SITE, "Local: " + siteName, SQL_OFFICERS_BY_SITE,
        statement -> statement.setString(1, siteName));
  }

  @Override
  public QueryResultModel findTurnoutByCommune() {
    return run(CeaQuery.TURNOUT_BY_COMMUNE, "Todas las comunas", SQL_TURNOUT_BY_COMMUNE,
        statement -> { });
  }

  @Override
  public QueryResultModel findCountResultsByTable(final int tableId) {
    return run(CeaQuery.COUNT_RESULTS_BY_TABLE, "Mesa id: " + tableId, SQL_COUNT_BY_TABLE,
        statement -> {
          statement.setInt(1, tableId);
          statement.setInt(2, tableId);
          statement.setInt(3, tableId);
        });
  }

  @Override
  public QueryResultModel findVotesByCandidateInCommune(final String commune) {
    return run(CeaQuery.VOTES_BY_CANDIDATE_IN_COMMUNE, "Comuna: " + commune,
        SQL_VOTES_BY_CANDIDATE, statement -> statement.setString(1, commune));
  }

  @FunctionalInterface
  interface ParameterBinder {
    void bind(PreparedStatement statement) throws SQLException;
  }

  private QueryResultModel run(
      final CeaQuery query, final String filter, final String sql, final ParameterBinder binder) {
    final String name = "Consulta " + query.getCaseNumber() + " - " + query.getTitle();
    try (Connection connection = connectionProvider.open();
        PreparedStatement statement = connection.prepareStatement(sql)) {
      binder.bind(statement);
      try (ResultSet resultSet = statement.executeQuery()) {
        return toResult(name, filter, resultSet);
      }
    } catch (final SQLException exception) {
      throw ReportDataUnavailableException.becauseQueryFailed(name, exception);
    }
  }

  private static QueryResultModel toResult(
      final String name, final String filter, final ResultSet resultSet) throws SQLException {
    final ResultSetMetaData meta = resultSet.getMetaData();
    final int columnCount = meta.getColumnCount();
    final List<String> columns = new ArrayList<>();
    for (int i = 1; i <= columnCount; i++) {
      columns.add(meta.getColumnLabel(i));
    }
    final List<List<String>> rows = new ArrayList<>();
    while (resultSet.next()) {
      final List<String> row = new ArrayList<>();
      for (int i = 1; i <= columnCount; i++) {
        row.add(asText(resultSet.getObject(i)));
      }
      rows.add(row);
    }
    return new QueryResultModel(name, filter, columns, rows, LocalDateTime.now());
  }

  private static String asText(final Object value) {
    if (value == null) {
      return "";
    }
    if (value instanceof BigDecimal decimal) {
      return decimal.stripTrailingZeros().scale() < 0
          ? decimal.toBigInteger().toString()
          : decimal.toPlainString();
    }
    return value.toString();
  }
}
