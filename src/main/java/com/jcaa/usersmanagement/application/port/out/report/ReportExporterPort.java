package com.jcaa.usersmanagement.application.port.out.report;

import com.jcaa.usersmanagement.application.service.dto.report.ReportExportRequest;
import com.jcaa.usersmanagement.application.service.dto.report.ReportExportResponse;

public interface ReportExporterPort {
  String format();
  ReportExportResponse export(ReportExportRequest request);
}
