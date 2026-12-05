package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller;

import com.jcaa.usersmanagement.application.port.in.ExportReportUseCase;
import com.jcaa.usersmanagement.application.port.in.NotifyReportUseCase;
import com.jcaa.usersmanagement.application.port.in.RunCeaQueryUseCase;
import com.jcaa.usersmanagement.application.service.dto.command.RunCeaQueryCommand;
import com.jcaa.usersmanagement.domain.enums.CeaQuery;
import com.jcaa.usersmanagement.domain.enums.ExportFormat;
import com.jcaa.usersmanagement.domain.model.ExportedReportModel;
import com.jcaa.usersmanagement.domain.model.QueryResultModel;
import lombok.RequiredArgsConstructor;

/** Puente entre la consola y los casos de uso de reportes del CEA 23. */
@RequiredArgsConstructor
public final class ReportController {

  private final RunCeaQueryUseCase runCeaQueryUseCase;
  private final ExportReportUseCase exportReportUseCase;
  private final NotifyReportUseCase notifyReportUseCase;

  public QueryResultModel runQuery(final CeaQuery query, final String parameter) {
    return runCeaQueryUseCase.execute(new RunCeaQueryCommand(query, parameter));
  }

  public ExportedReportModel export(final QueryResultModel result, final ExportFormat format) {
    return exportReportUseCase.export(result, format);
  }

  public void notifyReport(final ExportedReportModel report) {
    notifyReportUseCase.notifyReportGenerated(report);
  }
}
