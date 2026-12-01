package com.jcaa.usersmanagement.application.service.report;

import com.jcaa.usersmanagement.application.port.in.report.ExecuteNinoReportUseCase;
import com.jcaa.usersmanagement.application.port.out.report.NinoReportQueryPort;
import com.jcaa.usersmanagement.application.service.dto.report.ReportResult;
import java.time.LocalDate;

public final class ExecuteNinoReportService implements ExecuteNinoReportUseCase {
  private final NinoReportQueryPort queryPort;

  public ExecuteNinoReportService(final NinoReportQueryPort queryPort) {
    this.queryPort = queryPort;
  }

  @Override public ReportResult activeNinos() { return queryPort.activeNinos(); }
  @Override public ReportResult dischargedBetween(final LocalDate from, final LocalDate to) {
    if (from == null || to == null) throw new IllegalArgumentException("from and to are required");
    if (to.isBefore(from)) throw new IllegalArgumentException("to must be >= from");
    return queryPort.dischargedBetween(from, to);
  }
  @Override public ReportResult followUpsByNino(final String identityNumber) {
    if (identityNumber == null || identityNumber.isBlank()) throw new IllegalArgumentException("identityNumber is required");
    return queryPort.followUpsByNino(identityNumber.trim());
  }
  @Override public ReportResult ninosByProfessional(final String professional) {
    if (professional == null || professional.isBlank()) throw new IllegalArgumentException("professional is required");
    return queryPort.ninosByProfessional(professional.trim());
  }
  @Override public ReportResult admissionSummaryByYear() { return queryPort.admissionSummaryByYear(); }
}
