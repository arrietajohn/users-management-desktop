package com.jcaa.usersmanagement.application.port.in.report;

import com.jcaa.usersmanagement.application.service.dto.report.ReportResult;
import java.time.LocalDate;

public interface ExecuteNinoReportUseCase {
  ReportResult activeNinos();
  ReportResult dischargedBetween(LocalDate from, LocalDate to);
  ReportResult followUpsByNino(String identityNumber);
  ReportResult ninosByProfessional(String professional);
  ReportResult admissionSummaryByYear();
}
