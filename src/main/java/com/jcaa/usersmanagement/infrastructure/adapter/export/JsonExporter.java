
package com.jcaa.usersmanagement.infrastructure.adapter.export;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import com.jcaa.usersmanagement.application.port.out.ReportExportStrategy;
import com.jcaa.usersmanagement.domain.model.QueryResult;

import java.io.IOException;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class JsonExporter implements ReportExportStrategy {

    @Override
    public String extension() {
        return "json";
    }

    @Override
    public void export(QueryResult result, Path destination)
            throws IOException {

        Gson gson = new GsonBuilder()
                .setPrettyPrinting()
                .serializeNulls()
                .create();

        Map<String, Object> report = new LinkedHashMap<>();

        report.put("consulta", result.name());
        report.put("fecha", LocalDateTime.now().toString());
        report.put("total_registros", result.rowCount());
        report.put("columnas", result.columns());

        List<Map<String, Object>> records = new ArrayList<>();

        for (List<Object> row : result.rows()) {

            Map<String, Object> record = new LinkedHashMap<>();

            for (int i = 0; i < result.columns().size(); i++) {

                Object value = row.get(i);

                if (value != null
                        && !(value instanceof Number)
                        && !(value instanceof Boolean)
                        && !(value instanceof String)) {
                    value = value.toString();
                }

                record.put(result.columns().get(i), value);
            }

            records.add(record);
        }

        report.put("registros", records);

        try (Writer writer = Files.newBufferedWriter(
                destination, StandardCharsets.UTF_8)) {

            gson.toJson(report, writer);
        }
    }
}
