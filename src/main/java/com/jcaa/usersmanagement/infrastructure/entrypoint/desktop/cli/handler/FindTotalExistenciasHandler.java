package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler;

import java.util.List;

import com.jcaa.usersmanagement.application.port.in.GetTotalExistenciasUseCase;
import com.jcaa.usersmanagement.application.port.in.GetTotalExistenciasUseCase.ExistenciasResult;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ConsoleIO;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class FindTotalExistenciasHandler implements OperationHandler {

    private final GetTotalExistenciasUseCase getTotalExistenciasUseCase;
    private final ConsoleIO console;

    @Override
    public void handle() {
        console.println("\n--- TOTAL DE EXISTENCIAS ---");

        final List<ExistenciasResult> resultados =
                getTotalExistenciasUseCase.execute();

        if (resultados.isEmpty()) {
            console.println("No se encontraron registros de existencias.");
            return;
        }

        console.println("\nCantidad total por tipo de producto:");

        for (final ExistenciasResult resultado : resultados) {
            console.printf(
                    "%s: %d%n",
                    resultado.tipoProducto(),
                    resultado.cantidadTotal()
            );
        }
    }
}