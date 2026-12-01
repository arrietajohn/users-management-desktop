package com.jcaa.usersmanagement.application.service.dto.report;

import java.util.List;
import java.util.Map;

public record ReportResult(
    String code,
    String name,
    List<ReportColumn> columns,
    List<Map<String, Object>> rows) {
  public int totalRecords() {
    return rows == null ? 0 : rows.size();
  }
}
