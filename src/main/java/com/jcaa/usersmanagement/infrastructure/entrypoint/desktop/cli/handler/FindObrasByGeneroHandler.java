package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler;

import java.util.Arrays;
import java.util.List;

import com.jcaa.usersmanagement.application.model.ReportData;
import com.jcaa.usersmanagement.application.port.in.GetObrasByGeneroUseCase;
import com.jcaa.usersmanagement.application.port.in.GetObrasByGeneroUseCase.ObraGeneroResult;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ConsoleIO;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ReportExportPrompt;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class FindObrasByGeneroHandler implements OperationHandler {

    private final GetObrasByGeneroUseCase getObrasByGeneroUseCase;
    private final ConsoleIO consoleIO;
    private final ReportExportPrompt reportExportPrompt;

    @Override
    public void handle() {
        consoleIO.println("\n--- BUSCAR OBRAS POR GÉNERO MUSICAL ---");

        final String nombreGenero =
                consoleIO.readRequired("Ingrese el nombre del género musical: ");

        final List<ObraGeneroResult> resultados =
                getObrasByGeneroUseCase.execute(nombreGenero);

        if (resultados.isEmpty()) {
            consoleIO.println(
                    "No se encontraron obras para el género: " + nombreGenero);
            return;
        }

        consoleIO.println("\nObras encontradas:");

        for (final ObraGeneroResult resultado : resultados) {
            consoleIO.printf(
                    "ID género: %d | Género: %s | Código obra: %s | Obra: %s%n",
                    resultado.idGenero(),
                    resultado.genero(),
                    resultado.claveObra(),
                    resultado.obra()
            );
        }

        consoleIO.printf(
                "\nTotal de obras encontradas: %d%n",
                resultados.size()
        );

        final List<String> headers = List.of(
                "ID género",
                "Género",
                "Clave de obra",
                "Obra"
        );

        final List<List<Object>> rows = resultados.stream()
                .map(resultado -> Arrays.<Object>asList(
                        resultado.idGenero(),
                        resultado.genero(),
                        resultado.claveObra(),
                        resultado.obra()
                ))
                .toList();

        final ReportData reportData = new ReportData(
                "Obras por género",
                headers,
                rows
        );

        reportExportPrompt.exportIfRequested(reportData);
    }
}