package com.jcaa.usersmanagement.application.port.in;

import com.jcaa.usersmanagement.domain.enums.ExportFormat;
import com.jcaa.usersmanagement.domain.model.ExportedReportModel;
import com.jcaa.usersmanagement.domain.model.QueryResultModel;

public interface ExportReportUseCase {
  ExportedReportModel export(QueryResultModel result, ExportFormat format);
}
