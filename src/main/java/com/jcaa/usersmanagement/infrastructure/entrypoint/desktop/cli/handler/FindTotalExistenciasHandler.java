package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler;

import java.util.Arrays;
import java.util.List;

import com.jcaa.usersmanagement.application.model.ReportData;
import com.jcaa.usersmanagement.application.port.in.GetTotalExistenciasUseCase;
import com.jcaa.usersmanagement.application.port.in.GetTotalExistenciasUseCase.ExistenciasResult;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ConsoleIO;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ReportExportPrompt;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class FindTotalExistenciasHandler implements OperationHandler {

    private final GetTotalExistenciasUseCase getTotalExistenciasUseCase;
    private final ConsoleIO console;
    private final ReportExportPrompt reportExportPrompt;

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

        final List<String> headers = List.of(
                "Tipo de producto",
                "Cantidad total"
        );

        final List<List<Object>> rows = resultados.stream()
                .map(resultado -> Arrays.<Object>asList(
                        resultado.tipoProducto(),
                        resultado.cantidadTotal()
                ))
                .toList();

        final ReportData reportData = new ReportData(
                "Total de existencias",
                headers,
                rows
        );

        reportExportPrompt.exportIfRequested(reportData);
    }
}