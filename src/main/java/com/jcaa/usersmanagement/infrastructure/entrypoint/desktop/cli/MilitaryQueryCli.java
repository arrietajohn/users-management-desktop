
package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli;

import com.jcaa.usersmanagement.application.port.in.MilitaryQueryUseCase;
import com.jcaa.usersmanagement.domain.model.QueryResult;

import java.util.List;
import java.util.Scanner;

public final class MilitaryQueryCli {

    private final MilitaryQueryUseCase useCase;
    private final Scanner scanner;

    public MilitaryQueryCli(
            MilitaryQueryUseCase useCase,
            Scanner scanner) {

        this.useCase = useCase;
        this.scanner = scanner;
    }

    public void start() {

        boolean running = true;

        while (running) {

            System.out.println("\n======================================");
            System.out.println("     CONSULTAS DEL SERVICIO MILITAR");
            System.out.println("======================================");
            System.out.println("1. Listar batallones");
            System.out.println("2. Consultar informacion de un soldado");
            System.out.println("3. Soldados de la Fuerza Aerea");
            System.out.println("4. Entrenamientos del ultimo mes");
            System.out.println("5. Estadisticas de Infanteria");
            System.out.println("0. Regresar al menu principal");
            System.out.print("Seleccione una opcion: ");

            String option = scanner.nextLine().trim();

            try {

                switch (option) {

                    case "1" ->
                        printResult(useCase.listBattalions());

                    case "2" -> {

                        System.out.print("Ingrese ID del soldado: ");

                        String id = scanner.nextLine().trim();

                        printResult(useCase.findSoldier(id));
                    }

                    case "3" -> {

                        System.out.print("Ingrese codigo de unidad: ");

                        String code = scanner.nextLine().trim();

                        printResult(
                            useCase.findAirForceSoldiers(code)
                        );
                    }

                    case "4" ->
                        printResult(
                            useCase.listLastMonthTraining()
                        );

                    case "5" ->
                        printResult(useCase.infantryStatistics());

                    case "0" -> running = false;

                    default ->
                        System.out.println("Opcion no valida.");
                }

            } catch (IllegalArgumentException |
                     IllegalStateException e) {

                System.out.println("\nERROR: " + e.getMessage());
                System.out.println("Puede volver a intentarlo.");
            }
        }
    }

    private void printResult(QueryResult result) {

        System.out.println("\n======================================");
        System.out.println(result.name().toUpperCase());
        System.out.println("======================================");

        if (result.isEmpty()) {

            System.out.println("No se encontraron registros.");
            return;
        }

        int recordNumber = 1;

        for (List<Object> row : result.rows()) {

            System.out.println("\nRegistro " + recordNumber++);

            for (int i = 0; i < result.columns().size(); i++) {

                System.out.println(
                    result.columns().get(i)
                    + ": "
                    + row.get(i)
                );
            }

            System.out.println("--------------------------------------");
        }

        System.out.println(
            "Total de registros: " + result.rowCount()
        );
    }
}
