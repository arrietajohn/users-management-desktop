package com.jcaa.usersmanagement.infrastructure.adapter.persistence.repository;

import com.jcaa.usersmanagement.application.port.out.CeaQueryPort;
import com.jcaa.usersmanagement.domain.model.ConsultaCeaResultado;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.exception.PersistenceException;
import com.jcaa.usersmanagement.infrastructure.config.ExternalEnvConfig;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;

public final class CeaAlbumMusicalJdbcAdapter implements CeaQueryPort {

  private Connection getConnection() throws SQLException {
    return DriverManager.getConnection(
        ExternalEnvConfig.dbUrl(),
        ExternalEnvConfig.dbUser(),
        ExternalEnvConfig.dbPassword()
    );
  }

  // Consulta 1: Filtro parametrizado (Obras por género musical)
  @Override
  public ConsultaCeaResultado consultarObrasPorGenero(String genero) {
    String sql = """
        SELECT clave, nombre, genero, FK_id_comp_derechos AS compania_derechos
        FROM obra
        WHERE LOWER(genero) LIKE LOWER(?)
        ORDER BY nombre ASC
        """;
    return ejecutarConsulta(
        "C1_Obras_Por_Genero",
        List.of("clave", "nombre", "genero", "compania_derechos"),
        sql,
        ps -> ps.setString(1, "%" + genero + "%")
    );
  }

  // Consulta 2: JOIN triple + filtro parametrizado (Ediciones publicadas desde un año dado)
  @Override
  public ConsultaCeaResultado consultarEdicionesDesdeAnio(int anioMinimo) {
    String sql = """
        SELECT e.id_edicion, o.clave AS clave_obra, o.nombre AS obra,
               d.nombre AS discografica, d.pais_sede_cent AS pais_sede, e.fecha_edicion
        FROM edicion e
        INNER JOIN obra o ON e.FK_clave_obra = o.clave
        INNER JOIN discografica d ON e.FK_nombre_comp = d.nombre
        WHERE YEAR(e.fecha_edicion) >= ?
        ORDER BY e.fecha_edicion DESC
        """;
    return ejecutarConsulta(
        "C2_Ediciones_Desde_Anio",
        List.of("id_edicion", "clave_obra", "obra", "discografica", "pais_sede", "fecha_edicion"),
        sql,
        ps -> ps.setInt(1, anioMinimo)
    );
  }

  // Consulta 3: JOIN + filtro parametrizado (Pistas de un CD individual específico)
  @Override
  public ConsultaCeaResultado consultarPistasPorCd(String claveCd) {
    String sql = """
        SELECT o.clave AS clave_cd, o.nombre AS album, p.num_pista,
               p.titulo AS cancion, p.duracion AS duracion_segundos, c.pvp AS precio_cd
        FROM pista p
        INNER JOIN cd_individual c ON p.FK_clave_cd = c.clave_unica
        INNER JOIN obra o ON c.clave_unica = o.clave
        WHERE UPPER(c.clave_unica) = UPPER(?)
        ORDER BY p.num_pista ASC
        """;
    return ejecutarConsulta(
        "C3_Pistas_Por_CD",
        List.of("clave_cd", "album", "num_pista", "cancion", "duracion_segundos", "precio_cd"),
        sql,
        ps -> ps.setString(1, claveCd)
    );
  }

  // Consulta 4: Agregación COUNT + SUM + GROUP BY + JOIN (Total de pistas y duración por CD)
  @Override
  public ConsultaCeaResultado consultarResumenPistasPorCd() {
    String sql = """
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
    return ejecutarConsulta(
        "C4_Resumen_Pistas_Por_CD",
        List.of("clave_cd", "album", "genero", "total_pistas", "duracion_total_seg", "pvp", "stock"),
        sql,
        ps -> {}
    );
  }

  // Consulta 5: Agregación SUM + COUNT + JOIN + filtro opcional/general (Ingresos y unidades vendidas por obra)
  @Override
  public ConsultaCeaResultado consultarVentasPorObra() {
    String sql = """
        SELECT o.clave AS clave_obra, o.nombre AS obra, o.genero,
               COUNT(rv.id_venta) AS num_transacciones,
               SUM(rv.cantidad) AS unidades_vendidas,
               SUM(rv.cantidad * rv.precio_venta) AS ingresos_totales
        FROM reg_venta rv
        INNER JOIN obra o ON rv.clave_obra = o.clave
        GROUP BY o.clave, o.nombre, o.genero
        ORDER BY ingresos_totales DESC
        """;
    return ejecutarConsulta(
        "C5_Ventas_Totales_Por_Obra",
        List.of("clave_obra", "obra", "genero", "num_transacciones", "unidades_vendidas", "ingresos_totales"),
        sql,
        ps -> {}
    );
  }

  @FunctionalInterface
  private interface StatementBinder {
    void bind(PreparedStatement ps) throws SQLException;
  }

  private ConsultaCeaResultado ejecutarConsulta(
      String nombreConsulta, List<String> columnas, String sql, StatementBinder binder) {
    try (Connection conn = getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {

      binder.bind(ps);

      try (ResultSet rs = ps.executeQuery()) {
        List> filas = new ArrayList<>();
        while (rs.next()) {
          Map<String, Object> fila = new LinkedHashMap<>();
          for (String col : columnas) {
            Object val = rs.getObject(col);
            fila.put(col, val != null ? val.toString() : "N/A");
          }
          filas.add(fila);
        }
        return new ConsultaCeaResultado(nombreConsulta, columnas, filas, LocalDateTime.now());
      }
   } catch (Exception e) {
      throw PersistenceException.becauseConnectionFailed(e);
    }
          "Error conectando o consultando la base de datos remota: " + e.getMessage(), e);
    }
  }
}