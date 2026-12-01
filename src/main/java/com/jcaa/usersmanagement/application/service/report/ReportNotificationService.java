package com.jcaa.usersmanagement.application.service.report;

import com.jcaa.usersmanagement.application.port.out.report.ReportNotificationPort;
import com.jcaa.usersmanagement.application.service.dto.report.ReportNotificationRequest;

public final class ReportNotificationService {
  private final ReportNotificationPort notificationPort;

  public ReportNotificationService(final ReportNotificationPort notificationPort) {
    this.notificationPort = notificationPort;
  }

  public void notify(final ReportNotificationRequest request) {
    if (request.recipientEmail() == null || request.recipientEmail().isBlank()) {
      throw new IllegalArgumentException("Recipient email is required");
    }
    notificationPort.notify(request);
  }
}
