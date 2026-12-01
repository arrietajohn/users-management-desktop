package com.jcaa.usersmanagement.infrastructure.adapter.export;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.jcaa.usersmanagement.application.port.out.report.ReportExporterPort;
import com.jcaa.usersmanagement.application.service.dto.report.ReportExportRequest;
import com.jcaa.usersmanagement.application.service.dto.report.ReportExportResponse;
import java.io.IOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

public final class JsonReportExporterAdapter implements ReportExporterPort {
  private final Gson gson = new GsonBuilder().setPrettyPrinting().serializeNulls().create();

  @Override public String format() { return "json"; }

  @Override
  public ReportExportResponse export(final ReportExportRequest request) {
    try {
      final Path out = Path.of(request.outputPath());
      if (out.getParent() != null) Files.createDirectories(out.getParent());
      final Map<String, Object> payload = new LinkedHashMap<>();
      payload.put("code", request.report().code());
      payload.put("name", request.report().name());
      payload.put("generatedAt", LocalDateTime.now().toString());
      payload.put("totalRecords", request.report().totalRecords());
      payload.put("columns", request.report().columns());
      payload.put("rows", request.report().rows());
      try (Writer writer = Files.newBufferedWriter(out, StandardCharsets.UTF_8)) {
        gson.toJson(payload, writer);
      }
      return new ReportExportResponse(format(), out.toAbsolutePath().toString(), request.report().totalRecords());
    } catch (final IOException e) {
      throw new IllegalStateException("Failed to export JSON report", e);
    }
  }
}
