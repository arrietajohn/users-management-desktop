package com.jcaa.usersmanagement.infrastructure.adapter.persistence.repository;

import com.jcaa.usersmanagement.application.port.out.CeaQueryPort;
import com.jcaa.usersmanagement.domain.model.ConsultaCeaResultado;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.config.RemoteDatabaseConfig;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.exception.PersistenceException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Adaptador JDBC (sin ORM) del puerto {@link CeaQueryPort}. Abre una conexión por consulta contra
 * la base remota y usa {@link PreparedStatement} para todos los valores recibidos del usuario.
 */
public final class CeaAlbumMusicalJdbcAdapter implements CeaQueryPort {

  private static final DateTimeFormatter FECHA_HORA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

  private static final String SQL_OBRAS_POR_GENERO =
      """
      SELECT o.clave, o.nombre, o.genero, o.FK_id_comp_derechos AS compania_derechos
      FROM obra o
      WHERE LOWER(o.genero) LIKE LOWER(?)
      ORDER BY o.nombre ASC
      """;

  private static final String SQL_EDICIONES_POR_ANIO =
      """
      SELECT e.id_edicion, o.clave AS clave_obra, o.nombre AS obra,
             d.nombre AS discografica, d.pais_sede_cent AS pais_sede, e.fecha_edicion
      FROM edicion e
      INNER JOIN obra o ON e.FK_clave_obra = o.clave
      INNER JOIN discografica d ON e.FK_nombre_comp = d.nombre
      WHERE YEAR(e.fecha_edicion) = ?
      ORDER BY e.fecha_edicion ASC, e.id_edicion ASC
      """;

  private static final String SQL_PISTAS_POR_CD =
      """
      SELECT o.clave AS clave_cd, o.nombre AS album, p.num_pista,
             p.titulo AS cancion, p.duracion AS duracion_segundos, c.pvp AS precio_cd
      FROM pista p
      INNER JOIN cd_individual c ON p.FK_clave_cd = c.clave_unica
      INNER JOIN obra o ON c.clave_unica = o.clave
      WHERE UPPER(c.clave_unica) = UPPER(?)
      ORDER BY p.num_pista ASC
      """;

  private static final String SQL_RESUMEN_PISTAS_POR_CD =
      """
      SELECT c.clave_unica AS clave_cd, o.nombre AS album, o.genero,
             COUNT(p.num_pista) AS total_pistas,
             COALESCE(SUM(p.duracion), 0) AS duracion_total_seg,
             c.pvp, c.stock
      FROM cd_individual c
      INNER JOIN obra o ON c.clave_unica = o.clave
      LEFT JOIN pista p ON c.clave_unica = p.FK_clave_cd
      GROUP BY c.clave_unica, o.nombre, o.genero, c.pvp, c.stock
      ORDER BY total_pistas DESC, o.nombre ASC
      """;

  private static final String SQL_VENTAS_POR_PERIODO =
      """
      SELECT o.clave AS clave_obra, o.nombre AS obra, o.genero,
             COUNT(rv.id_venta) AS num_transacciones,
             SUM(rv.cantidad) AS unidades_vendidas,
             SUM(rv.cantidad * rv.precio_venta) AS ingresos_totales
      FROM reg_venta rv
      INNER JOIN obra o ON rv.clave_obra = o.clave
      WHERE DATE(rv.fecha) BETWEEN ? AND ?
      GROUP BY o.clave, o.nombre, o.genero
      ORDER BY ingresos_totales DESC, o.nombre ASC
      """;

  @FunctionalInterface
  interface ConnectionProvider {
    Connection open() throws SQLException;
  }

  @FunctionalInterface
  private interface StatementBinder {
    void bind(PreparedStatement statement) throws SQLException;
  }

  private final ConnectionProvider connectionProvider;

  public CeaAlbumMusicalJdbcAdapter(final RemoteDatabaseConfig config) {
    this(
        () ->
            DriverManager.getConnection(
                config.buildJdbcUrl(), config.username(), config.password()));
  }

  // Package-private: permite inyectar otra fuente de conexiones en pruebas.
  CeaAlbumMusicalJdbcAdapter(final ConnectionProvider connectionProvider) {
    this.connectionProvider = connectionProvider;
  }

  @Override
  public ConsultaCeaResultado consultarObrasPorGenero(final String genero) {
    return ejecutar(
        "C1_Obras_Por_Genero",
        Map.of("genero", genero),
        SQL_OBRAS_POR_GENERO,
        ps -> ps.setString(1, "%" + escaparLike(genero) + "%"));
  }

  @Override
  public ConsultaCeaResultado consultarEdicionesPorAnio(final int anio) {
    return ejecutar(
        "C2_Ediciones_Por_Anio",
        Map.of("anio", String.valueOf(anio)),
        SQL_EDICIONES_POR_ANIO,
        ps -> ps.setInt(1, anio));
  }

  @Override
  public ConsultaCeaResultado consultarPistasPorCd(final String claveCd) {
    return ejecutar(
        "C3_Pistas_Por_CD",
        Map.of("claveCd", claveCd),
        SQL_PISTAS_POR_CD,
        ps -> ps.setString(1, claveCd));
  }

  @Override
  public ConsultaCeaResultado consultarResumenPistasPorCd() {
    return ejecutar("C4_Resumen_Pistas_Por_CD", Map.of(), SQL_RESUMEN_PISTAS_POR_CD, ps -> {});
  }

  @Override
  public ConsultaCeaResultado consultarVentasPorPeriodo(
      final LocalDate desde, final LocalDate hasta) {
    final Map<String, String> parametros = new LinkedHashMap<>();
    parametros.put("desde", desde.toString());
    parametros.put("hasta", hasta.toString());
    return ejecutar(
        "C5_Ventas_Por_Periodo",
        parametros,
        SQL_VENTAS_POR_PERIODO,
        ps -> {
          ps.setString(1, desde.toString());
          ps.setString(2, hasta.toString());
        });
  }

  // ── ejecución común ─────────────────────────────────────────────────────────────────────────

  private ConsultaCeaResultado ejecutar(
      final String nombreConsulta,
      final Map<String, String> parametros,
      final String sql,
      final StatementBinder binder) {
    final Connection connection = abrirConexion();
    try (connection;
        PreparedStatement statement = connection.prepareStatement(sql)) {
      binder.bind(statement);
      try (ResultSet resultSet = statement.executeQuery()) {
        return mapear(nombreConsulta, parametros, resultSet);
      }
    } catch (final SQLException exception) {
      throw PersistenceException.becauseCeaQueryFailed(nombreConsulta, exception);
    }
  }

  private Connection abrirConexion() {
    try {
      return connectionProvider.open();
    } catch (final SQLException exception) {
      throw PersistenceException.becauseConnectionFailed(exception);
    }
  }

  private static ConsultaCeaResultado mapear(
      final String nombreConsulta, final Map<String, String> parametros, final ResultSet resultSet)
      throws SQLException {
    final ResultSetMetaData metaData = resultSet.getMetaData();
    final List<String> columnas = new ArrayList<>();
    for (int i = 1; i <= metaData.getColumnCount(); i++) {
      columnas.add(metaData.getColumnLabel(i));
    }

    final List<Map<String, Object>> filas = new ArrayList<>();
    while (resultSet.next()) {
      final Map<String, Object> fila = new LinkedHashMap<>();
      for (int i = 0; i < columnas.size(); i++) {
        fila.put(columnas.get(i), normalizar(resultSet.getObject(i + 1)));
      }
      filas.add(fila);
    }
    return new ConsultaCeaResultado(nombreConsulta, parametros, columnas, filas, LocalDateTime.now());
  }

  /** Fechas como texto ISO; números y textos se conservan con su tipo. */
  private static Object normalizar(final Object valor) {
    if (valor instanceof Timestamp timestamp) {
      return timestamp.toLocalDateTime().format(FECHA_HORA);
    }
    if (valor instanceof LocalDateTime fechaHora) {
      return fechaHora.format(FECHA_HORA);
    }
    if (valor instanceof java.sql.Date fecha) {
      return fecha.toLocalDate().toString();
    }
    if (valor instanceof LocalDate fecha) {
      return fecha.toString();
    }
    return valor;
  }

  /** Evita que '%', '_' o '\' escritos por el usuario se interpreten como comodines del LIKE. */
  private static String escaparLike(final String texto) {
    return texto.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
  }
}
