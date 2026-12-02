package com.jcaa.usersmanagement.infrastructure.adapter.export;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.jcaa.usersmanagement.application.model.ReportData;
import com.jcaa.usersmanagement.application.port.out.ReportExporterPort;

public final class JsonReportExporterAdapter implements ReportExporterPort {

    private final ObjectMapper objectMapper;

    public JsonReportExporterAdapter() {
        final SimpleModule dateModule = new SimpleModule();
        dateModule.addSerializer(LocalDate.class, ToStringSerializer.instance);

        this.objectMapper = new ObjectMapper()
                .registerModule(dateModule)
                .enable(SerializationFeature.INDENT_OUTPUT);
    }

    @Override
    public String getFormat() {
        return "JSON";
    }

    @Override
    public Path export(
            final ReportData reportData,
            final Path outputPath
    ) throws IOException {

        if (reportData == null) {
            throw new IllegalArgumentException(
                    "Los datos del reporte no pueden ser nulos"
            );
        }

        if (outputPath == null) {
            throw new IllegalArgumentException(
                    "La ruta del archivo no puede ser nula"
            );
        }

        final Path parent = outputPath.toAbsolutePath().getParent();

        if (parent != null) {
            Files.createDirectories(parent);
        }

        objectMapper.writeValue(outputPath.toFile(), reportData);

        return outputPath;
    }
}