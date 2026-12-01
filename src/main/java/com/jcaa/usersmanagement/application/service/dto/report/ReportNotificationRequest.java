package com.jcaa.usersmanagement.application.service.dto.report;

public record ReportNotificationRequest(
    String queryName, String format, int recordCount, String recipientEmail) {}
