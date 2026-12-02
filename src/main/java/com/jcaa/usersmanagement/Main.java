package com.jcaa.usersmanagement;

import java.util.Scanner;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.jcaa.usersmanagement.infrastructure.config.DependencyContainer;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.UserManagementCli;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ConsoleIO;

public final class Main {

    private static final Logger log =
            LoggerFactory.getLogger(Main.class);

    public static void main(final String[] args) {

        log.info("Starting Users Management System...");

        final DependencyContainer container =
                new DependencyContainer();

        try (final Scanner scanner = new Scanner(System.in)) {

            new UserManagementCli(
                    container.userController(),
                    container.createColeccionUseCase(),
                    container.getColeccionByNumeroUseCase(),
                    container.updateColeccionUseCase(),
                    container.deleteColeccionUseCase(),
                    container.getAllColeccionesUseCase(),

                    // Consulta 1: obras por artista
                    container.getObrasByArtistaUseCase(),

                    // Consulta 2: obras por género
                    container.getObrasByGeneroUseCase(),

                    // Consulta 3: obras por año de edición
                    container.getObrasByAnioUseCase(),

                    // Consulta 4: detalles de una colección
                    container.getDetalleColeccionUseCase(),

                    // Consulta 5: cantidad total de existencias
                    container.getTotalExistenciasUseCase(),

                    // Servicio de exportación de reportes
                    container.exportReportService(),

                    // Servicio de notificación de reportes por correo
                    container.reportNotificationService(),

                    new ConsoleIO(scanner, System.out))
                    .start();
        }
    }
}