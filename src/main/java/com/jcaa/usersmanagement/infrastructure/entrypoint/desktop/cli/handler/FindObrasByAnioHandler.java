package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler;

import java.util.List;

import com.jcaa.usersmanagement.application.port.in.GetObrasByAnioUseCase;
import com.jcaa.usersmanagement.application.port.in.GetObrasByAnioUseCase.ObraAnioResult;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ConsoleIO;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class FindObrasByAnioHandler implements OperationHandler {

    private final GetObrasByAnioUseCase getObrasByAnioUseCase;
    private final ConsoleIO consoleIO;

    @Override
    public void handle() {
        consoleIO.println("\n--- BUSCAR OBRAS POR AÑO DE EDICIÓN ---");

        final int anio =
                consoleIO.readInt("Ingrese el año de edición: ");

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
                    "ID edición: %d | Fecha: %s | Código obra: %s "
                    + "| Obra: %s | Compañía discográfica: %s%n",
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
    }
}