package com.jcaa.usersmanagement.infrastructure.adapter.persistence.report;

import com.jcaa.usersmanagement.application.port.out.report.NinoReportQueryPort;
import com.jcaa.usersmanagement.application.service.dto.report.ReportColumn;
import com.jcaa.usersmanagement.application.service.dto.report.ReportResult;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.exception.PersistenceException;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class NinoReportQueryMySQLAdapter implements NinoReportQueryPort {
  private final Connection connection;

  public NinoReportQueryMySQLAdapter(final Connection connection) {
    this.connection = connection;
  }

  @Override
  public ReportResult activeNinos() {
    final String sql = "SELECT identity_number, name, enrollment_number, birth_date, admission_date " +
        "FROM ninos WHERE discharge_date IS NULL ORDER BY admission_date DESC, name ASC";
    final List<ReportColumn> cols = List.of(
        c("identity_number","Identity"), c("name","Name"), c("enrollment_number","Enrollment"),
        c("birth_date","Birth Date"), c("admission_date","Admission Date"));
    return run("Q1", "Niños activos", sql, cols, ps -> {});
  }

  @Override
  public ReportResult dischargedBetween(final LocalDate from, final LocalDate to) {
    final String sql = "SELECT identity_number, name, admission_date, discharge_date " +
        "FROM ninos WHERE discharge_date IS NOT NULL AND discharge_date BETWEEN ? AND ? " +
        "ORDER BY discharge_date DESC, name ASC";
    final List<ReportColumn> cols = List.of(
        c("identity_number","Identity"), c("name","Name"), c("admission_date","Admission Date"), c("discharge_date","Discharge Date"));
    return run("Q2", "Niños egresados por rango de fechas", sql, cols, ps -> { ps.setDate(1, Date.valueOf(from)); ps.setDate(2, Date.valueOf(to)); });
  }

  @Override
  public ReportResult followUpsByNino(final String identityNumber) {
    final String sql = "SELECT n.identity_number, n.name, s.seguimiento_date, s.professional, s.status, s.notes " +
        "FROM ninos n INNER JOIN seguimientos s ON s.nino_identity = n.identity_number " +
        "WHERE n.identity_number = ? ORDER BY s.seguimiento_date DESC";
    final List<ReportColumn> cols = List.of(
        c("identity_number","Identity"), c("name","Name"), c("seguimiento_date","Follow-up Date"),
        c("professional","Professional"), c("status","Status"), c("notes","Notes"));
    return run("Q3", "Seguimientos por niño", sql, cols, ps -> ps.setString(1, identityNumber));
  }

  @Override
  public ReportResult ninosByProfessional(final String professional) {
    final String sql = "SELECT s.professional, n.identity_number, n.name, COUNT(s.id) AS total_seguimientos, MAX(s.seguimiento_date) AS ultimo_seguimiento " +
        "FROM seguimientos s INNER JOIN ninos n ON n.identity_number = s.nino_identity " +
        "WHERE s.professional = ? GROUP BY s.professional, n.identity_number, n.name ORDER BY total_seguimientos DESC, n.name ASC";
    final List<ReportColumn> cols = List.of(
        c("professional","Professional"), c("identity_number","Identity"), c("name","Name"),
        c("total_seguimientos","Total Follow-ups"), c("ultimo_seguimiento","Last Follow-up"));
    return run("Q4", "Niños atendidos por profesional", sql, cols, ps -> ps.setString(1, professional));
  }

  @Override
  public ReportResult admissionSummaryByYear() {
    final String sql = "SELECT EXTRACT(YEAR FROM admission_date)::INT AS anio, COUNT(*) AS total_ingresos, " +
        "SUM(CASE WHEN discharge_date IS NULL THEN 1 ELSE 0 END) AS activos, " +
        "SUM(CASE WHEN discharge_date IS NOT NULL THEN 1 ELSE 0 END) AS egresados " +
        "FROM ninos GROUP BY EXTRACT(YEAR FROM admission_date)::INT ORDER BY anio DESC";
    final List<ReportColumn> cols = List.of(
        c("anio","Year"), c("total_ingresos","Admissions"), c("activos","Active"), c("egresados","Discharged"));
    return run("Q5", "Resumen de admisiones por año", sql, cols, ps -> {});
  }

  private interface Binder { void bind(PreparedStatement ps) throws SQLException; }

  private ReportResult run(final String code, final String name, final String sql, final List<ReportColumn> cols, final Binder binder) {
    try (PreparedStatement ps = connection.prepareStatement(sql)) {
      binder.bind(ps);
      try (ResultSet rs = ps.executeQuery()) {
        final List<Map<String, Object>> rows = new ArrayList<>();
        while (rs.next()) {
          final Map<String, Object> row = new LinkedHashMap<>();
          for (final ReportColumn col : cols) row.put(col.key(), rs.getObject(col.key()));
          rows.add(row);
        }
        return new ReportResult(code, name, cols, rows);
      }
    } catch (final SQLException e) {
      throw new PersistenceException("Failed to execute report " + code + ": " + e.getMessage(), e);
    }
  }

  private static ReportColumn c(final String key, final String label) { return new ReportColumn(key, label); }
}
