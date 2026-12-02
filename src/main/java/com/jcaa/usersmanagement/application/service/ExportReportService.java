package com.jcaa.usersmanagement.application.service;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;

import com.jcaa.usersmanagement.application.model.ReportData;
import com.jcaa.usersmanagement.application.port.out.ReportExporterPort;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class ExportReportService {

    private final List<ReportExporterPort> exporters;

    public Path execute(
            final ReportData reportData,
            final String format,
            final Path outputPath
    ) throws IOException {

        if (reportData == null) {
            throw new IllegalArgumentException(
                    "Los datos del reporte no pueden ser nulos"
            );
        }

        if (format == null || format.isBlank()) {
            throw new IllegalArgumentException(
                    "Debe especificar un formato de exportación"
            );
        }

        if (outputPath == null) {
            throw new IllegalArgumentException(
                    "Debe especificar la ruta del archivo"
            );
        }

        final String requestedFormat = format.trim().toUpperCase(Locale.ROOT);

        final ReportExporterPort exporter = exporters.stream()
                .filter(candidate ->
                        candidate.getFormat().equalsIgnoreCase(requestedFormat))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Formato de exportación no soportado: " + format
                ));

        return exporter.export(reportData, outputPath);
    }
}