package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler;

import com.jcaa.usersmanagement.application.port.in.GetObrasByArtistaUseCase;
import com.jcaa.usersmanagement.application.port.in.GetObrasByArtistaUseCase.ObraArtistaResult;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ConsoleIO;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RequiredArgsConstructor
public final class FindObrasByArtistaHandler implements OperationHandler {

    private final GetObrasByArtistaUseCase getObrasByArtistaUseCase;
    private final ConsoleIO consoleIO;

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
    }
}
