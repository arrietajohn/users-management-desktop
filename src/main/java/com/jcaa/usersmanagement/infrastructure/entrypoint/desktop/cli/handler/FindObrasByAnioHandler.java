package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler;

import java.util.Arrays;
import java.util.List;

import com.jcaa.usersmanagement.application.model.ReportData;
import com.jcaa.usersmanagement.application.port.in.GetObrasByAnioUseCase;
import com.jcaa.usersmanagement.application.port.in.GetObrasByAnioUseCase.ObraAnioResult;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ConsoleIO;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ReportExportPrompt;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class FindObrasByAnioHandler implements OperationHandler {

    private final GetObrasByAnioUseCase getObrasByAnioUseCase;
    private final ConsoleIO consoleIO;
    private final ReportExportPrompt reportExportPrompt;

    @Override
    public void handle() {
        consoleIO.println("\n--- BUSCAR OBRAS POR AÑO DE EDICIÓN ---");

        final int anio = consoleIO.readInt("Ingrese el año de edición: ");

        final List<ObraAnioResult> resultados =
                getObrasByAnioUseCase.execute(anio);

        if (resultados.isEmpty()) {
            consoleIO.println(
                    "No se encontraron obras editadas en el año: " + anio);
            return;
        }

        consoleIO.println("\nObras encontradas:");

        for (final ObraAnioResult resultado : resultados) {
            consoleIO.printf(
                    "ID edición: %d | Fecha: %s | Código obra: %s | Obra: %s | Compañía: %s%n",
                    resultado.idEdicion(),
                    resultado.fechaEdicion(),
                    resultado.claveObra(),
                    resultado.obra(),
                    resultado.companiaDiscografica()
            );
        }

        consoleIO.printf(
                "\nTotal de obras encontradas: %d%n",
                resultados.size()
        );

        final List<String> headers = List.of(
                "ID edición",
                "Fecha de edición",
                "Clave de obra",
                "Obra",
                "Compañía discográfica"
        );

        final List<List<Object>> rows = resultados.stream()
                .map(resultado -> Arrays.<Object>asList(
                        resultado.idEdicion(),
                        resultado.fechaEdicion(),
                        resultado.claveObra(),
                        resultado.obra(),
                        resultado.companiaDiscografica()
                ))
                .toList();

        final ReportData reportData = new ReportData(
                "Obras por año de edición",
                headers,
                rows
        );

        reportExportPrompt.exportIfRequested(reportData);
    }
}