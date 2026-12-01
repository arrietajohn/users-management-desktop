package com.jcaa.usersmanagement.application.port.out.report;

import com.jcaa.usersmanagement.application.service.dto.report.ReportNotificationRequest;

public interface ReportNotificationPort {
  void notify(ReportNotificationRequest request);
}
