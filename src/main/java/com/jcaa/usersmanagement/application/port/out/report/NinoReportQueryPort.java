package com.jcaa.usersmanagement.application.port.out.report;

import com.jcaa.usersmanagement.application.service.dto.report.ReportResult;
import java.time.LocalDate;

public interface NinoReportQueryPort {
  ReportResult activeNinos();
  ReportResult dischargedBetween(LocalDate from, LocalDate to);
  ReportResult followUpsByNino(String identityNumber);
  ReportResult ninosByProfessional(String professional);
  ReportResult admissionSummaryByYear();
}
