package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller;

import com.jcaa.usersmanagement.application.port.in.report.ExecuteNinoReportUseCase;
import com.jcaa.usersmanagement.application.service.dto.report.ReportExportRequest;
import com.jcaa.usersmanagement.application.service.dto.report.ReportExportResponse;
import com.jcaa.usersmanagement.application.service.dto.report.ReportNotificationRequest;
import com.jcaa.usersmanagement.application.service.dto.report.ReportResult;
import com.jcaa.usersmanagement.application.service.report.ReportExportService;
import com.jcaa.usersmanagement.application.service.report.ReportNotificationService;
import java.time.LocalDate;

public final class ReportController {
  private final ExecuteNinoReportUseCase reportUseCase;
  private final ReportExportService exportService;
  private final ReportNotificationService notificationService;

  public ReportController(final ExecuteNinoReportUseCase reportUseCase,
                          final ReportExportService exportService,
                          final ReportNotificationService notificationService) {
    this.reportUseCase = reportUseCase;
    this.exportService = exportService;
    this.notificationService = notificationService;
  }

  public ReportResult activeNinos() { return reportUseCase.activeNinos(); }
  public ReportResult dischargedBetween(final LocalDate from, final LocalDate to) { return reportUseCase.dischargedBetween(from, to); }
  public ReportResult followUpsByNino(final String identityNumber) { return reportUseCase.followUpsByNino(identityNumber); }
  public ReportResult ninosByProfessional(final String professional) { return reportUseCase.ninosByProfessional(professional); }
  public ReportResult admissionSummaryByYear() { return reportUseCase.admissionSummaryByYear(); }

  public ReportExportResponse export(final ReportResult report, final String format, final String outputPath) {
    return exportService.export(new ReportExportRequest(report, format, outputPath));
  }

  public void notify(final ReportResult report, final String format, final String recipientEmail) {
    notificationService.notify(new ReportNotificationRequest(report.name(), format, report.totalRecords(), recipientEmail));
  }
}
