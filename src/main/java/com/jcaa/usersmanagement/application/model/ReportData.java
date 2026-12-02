package com.jcaa.usersmanagement.application.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public record ReportData(
        String title,
        List<String> headers,
        List<List<Object>> rows
) {

    public ReportData {
        Objects.requireNonNull(title, "El título del reporte no puede ser nulo");
        Objects.requireNonNull(headers, "Los encabezados no pueden ser nulos");
        Objects.requireNonNull(rows, "Las filas no pueden ser nulas");

        headers = Collections.unmodifiableList(new ArrayList<>(headers));

        List<List<Object>> copiedRows = new ArrayList<>();

        for (List<Object> row : rows) {
            Objects.requireNonNull(row, "Una fila no puede ser nula");

            if (row.size() != headers.size()) {
                throw new IllegalArgumentException(
                        "La cantidad de datos de una fila debe coincidir con los encabezados"
                );
            }

            copiedRows.add(
                    Collections.unmodifiableList(new ArrayList<>(row))
            );
        }

        rows = Collections.unmodifiableList(copiedRows);
    }
}