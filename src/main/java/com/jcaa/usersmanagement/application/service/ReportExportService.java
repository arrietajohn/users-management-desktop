
package com.jcaa.usersmanagement.application.service;

import com.jcaa.usersmanagement.application.port.out.ReportExportStrategy;
import com.jcaa.usersmanagement.domain.model.QueryResult;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class ReportExportService {

    private final Map<String, ReportExportStrategy> strategies =
            new HashMap<>();

    public ReportExportService(
            List<ReportExportStrategy> exporters) {

        for (ReportExportStrategy exporter : exporters) {

            strategies.put(exporter.extension(), exporter);
        }
    }

    public Path export(QueryResult result, String format)
            throws IOException {

        ReportExportStrategy strategy = strategies.get(format);

        if (strategy == null) {

            throw new IllegalArgumentException(
                    "Formato no soportado.");
        }

        Path directory = Path.of("reports");

        Files.createDirectories(directory);

        String date = LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));

        String name = result.name()
                .replaceAll("[^a-zA-Z0-9]+", "_");

        String unique = UUID.randomUUID()
                .toString().substring(0, 8);

        Path destination = directory.resolve(
                name + "_" + date + "_" + unique
                + "." + strategy.extension());

        try {

            strategy.export(result, destination);

            return destination.toAbsolutePath();

        } catch (IOException | RuntimeException e) {

            try {
                Files.deleteIfExists(destination);
            } catch (IOException cleanupError) {
                e.addSuppressed(cleanupError);
            }

            throw e;
        }
    }
}
