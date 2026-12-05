package com.jcaa.usersmanagement.application.port.in;

import com.jcaa.usersmanagement.domain.model.ExportedReportModel;

public interface NotifyReportUseCase {
  /** Envia el aviso de reporte generado. Si el SMTP falla lanza EmailSenderException. */
  void notifyReportGenerated(ExportedReportModel report);
}
