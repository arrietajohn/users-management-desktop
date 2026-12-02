package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler;

import java.util.Arrays;
import java.util.List;

import com.jcaa.usersmanagement.application.model.ReportData;
import com.jcaa.usersmanagement.application.port.in.GetDetalleColeccionUseCase;
import com.jcaa.usersmanagement.application.port.in.GetDetalleColeccionUseCase.ColeccionDetalleResult;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ConsoleIO;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ReportExportPrompt;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class FindDetalleColeccionHandler implements OperationHandler {

    private final GetDetalleColeccionUseCase getDetalleColeccionUseCase;
    private final ConsoleIO console;
    private final ReportExportPrompt reportExportPrompt;

    @Override
    public void handle() {
        console.println("\n--- DETALLES DE UNA COLECCIÓN ---");

        final int numeroColeccion =
                console.readInt("Ingrese el número de la colección: ");

        final List<ColeccionDetalleResult> resultados =
                getDetalleColeccionUseCase.execute(numeroColeccion);

        if (resultados.isEmpty()) {
            console.println(
                    "No se encontraron datos para la colección: "
                            + numeroColeccion);
            return;
        }

        console.println("\nDetalles de la colección:");
        console.printf("Número de colección: %d%n",
                resultados.get(0).numeroColeccion());
        console.printf("Promotor: %s%n",
                resultados.get(0).promotor());

        console.println("\nCD que componen la colección:");

        for (final ColeccionDetalleResult resultado : resultados) {
            console.printf(
                    "CD: %d | Obra: %s | Precio: $%s%n",
                    resultado.numeroCd(),
                    resultado.obra(),
                    resultado.precioCd()
            );
        }

        console.printf(
                "\nPrecio total de la colección: $%s%n",
                resultados.get(0).precioTotalColeccion()
        );

        final List<String> headers = List.of(
                "Número de colección",
                "Promotor",
                "Número de CD",
                "Obra",
                "Precio del CD",
                "Precio total de la colección"
        );

        final List<List<Object>> rows = resultados.stream()
                .map(resultado -> Arrays.<Object>asList(
                        resultado.numeroColeccion(),
                        resultado.promotor(),
                        resultado.numeroCd(),
                        resultado.obra(),
                        resultado.precioCd(),
                        resultado.precioTotalColeccion()
                ))
                .toList();

        final ReportData reportData = new ReportData(
                "Detalle de colección",
                headers,
                rows
        );

        reportExportPrompt.exportIfRequested(reportData);
    }
}