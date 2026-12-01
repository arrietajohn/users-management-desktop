package com.jcaa.usersmanagement.application.service.dto.report;

public record ReportExportRequest(ReportResult report, String format, String outputPath) {}
