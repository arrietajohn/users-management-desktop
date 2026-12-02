package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler;

import java.util.Arrays;
import java.util.List;

import com.jcaa.usersmanagement.application.model.ReportData;
import com.jcaa.usersmanagement.application.port.in.GetObrasByArtistaUseCase;
import com.jcaa.usersmanagement.application.port.in.GetObrasByArtistaUseCase.ObraArtistaResult;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ConsoleIO;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ReportExportPrompt;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class FindObrasByArtistaHandler implements OperationHandler {

    private final GetObrasByArtistaUseCase getObrasByArtistaUseCase;
    private final ConsoleIO consoleIO;
    private final ReportExportPrompt reportExportPrompt;

    @Override
    public void handle() {
        consoleIO.println("\n--- BUSCAR OBRAS POR ARTISTA ---");

        final String nombreArtista =
                consoleIO.readRequired("Ingrese el nombre del artista: ");

        final List<ObraArtistaResult> resultados =
                getObrasByArtistaUseCase.execute(nombreArtista);

        if (resultados.isEmpty()) {
            consoleIO.println(
                    "No se encontraron obras para el artista: " + nombreArtista);
            return;
        }

        consoleIO.println("\nObras encontradas:");

        for (final ObraArtistaResult resultado : resultados) {
            consoleIO.printf(
                    "ID artista: %d | Artista: %s | Código obra: %s | Obra: %s%n",
                    resultado.idArtista(),
                    resultado.artista(),
                    resultado.claveObra(),
                    resultado.obra()
            );
        }

        consoleIO.printf(
                "\nTotal de obras encontradas: %d%n",
                resultados.size()
        );

        // Preparar los resultados para la exportación
        final List<String> headers = List.of(
                "ID artista",
                "Artista",
                "Clave de obra",
                "Obra"
        );

        final List<List<Object>> rows = resultados.stream()
                .map(resultado -> Arrays.<Object>asList(
                        resultado.idArtista(),
                        resultado.artista(),
                        resultado.claveObra(),
                        resultado.obra()
                ))
                .toList();

        final ReportData reportData = new ReportData(
                "Obras por artista",
                headers,
                rows
        );

        // Ofrecer la exportación de los resultados
        reportExportPrompt.exportIfRequested(reportData);
    }
}