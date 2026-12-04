package com.jcaa.usersmanagement.application.port.in;

import com.jcaa.usersmanagement.domain.enums.ExportFormat;
import com.jcaa.usersmanagement.domain.model.ExportedReport;
import com.jcaa.usersmanagement.domain.model.QueryReport;

/** Exporta el resultado de cualquier consulta del CEA al formato elegido. */
public interface ExportQueryReportUseCase {
  ExportedReport execute(QueryReport report, ExportFormat format);
}
