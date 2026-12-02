package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli;

import java.util.Map;
import java.util.Optional;

import com.jcaa.usersmanagement.application.port.in.CreateColeccionUseCase;
import com.jcaa.usersmanagement.application.port.in.DeleteColeccionUseCase;
import com.jcaa.usersmanagement.application.port.in.GetAllColeccionesUseCase;
import com.jcaa.usersmanagement.application.port.in.GetColeccionByNumeroUseCase;
import com.jcaa.usersmanagement.application.port.in.GetDetalleColeccionUseCase;
import com.jcaa.usersmanagement.application.port.in.GetObrasByAnioUseCase;
import com.jcaa.usersmanagement.application.port.in.GetObrasByArtistaUseCase;
import com.jcaa.usersmanagement.application.port.in.GetObrasByGeneroUseCase;
import com.jcaa.usersmanagement.application.port.in.GetTotalExistenciasUseCase;
import com.jcaa.usersmanagement.application.port.in.UpdateColeccionUseCase;
import com.jcaa.usersmanagement.application.service.ExportReportService;
import com.jcaa.usersmanagement.application.service.ReportNotificationService;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.CreateColeccionHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.CreateUserHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.DeleteColeccionHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.DeleteUserHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.FindColeccionHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.FindDetalleColeccionHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.FindObrasByAnioHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.FindObrasByArtistaHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.FindObrasByGeneroHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.FindTotalExistenciasHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.FindUserByIdHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.ListColeccionesHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.ListUsersHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.LoginHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.OperationHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.UpdateColeccionHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.UpdateUserHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ColeccionResponsePrinter;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ConsoleIO;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ReportExportPrompt;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.UserResponsePrinter;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.menu.MenuOption;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.UserController;

import jakarta.validation.ConstraintViolationException;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class UserManagementCli {

    private static final String BANNER =
            """
            ==========================================
                 Users Management System
            ==========================================""";

    private static final String MENU_BORDER =
            "  ==========================================";

    private final UserController userController;
    private final CreateColeccionUseCase createColeccionUseCase;
    private final GetColeccionByNumeroUseCase getColeccionByNumeroUseCase;
    private final UpdateColeccionUseCase updateColeccionUseCase;
    private final DeleteColeccionUseCase deleteColeccionUseCase;
    private final GetAllColeccionesUseCase getAllColeccionesUseCase;

    // Consulta 1: obras por artista
    private final GetObrasByArtistaUseCase getObrasByArtistaUseCase;

    // Consulta 2: obras por género
    private final GetObrasByGeneroUseCase getObrasByGeneroUseCase;

    // Consulta 3: obras por año de edición
    private final GetObrasByAnioUseCase getObrasByAnioUseCase;

    // Consulta 4: detalles de una colección
    private final GetDetalleColeccionUseCase getDetalleColeccionUseCase;

    // Consulta 5: cantidad total de CD y colecciones
    private final GetTotalExistenciasUseCase getTotalExistenciasUseCase;

    // Servicio de exportación de reportes
    private final ExportReportService exportReportService;

    // Servicio de notificación de reportes por correo
    private final ReportNotificationService reportNotificationService;

    private final ConsoleIO console;

    public void start() {
        console.println(BANNER);

        final UserResponsePrinter userPrinter =
                new UserResponsePrinter(console);

        final ColeccionResponsePrinter coleccionPrinter =
                new ColeccionResponsePrinter(console);

        // Componente compartido para exportar los resultados
        final ReportExportPrompt reportExportPrompt =
                new ReportExportPrompt(
                        console,
                        exportReportService,
                        reportNotificationService);
        // Construir los controladores de las opciones del menú
        final Map<MenuOption, OperationHandler> handlers =
                buildHandlers(
                        userPrinter,
                        coleccionPrinter,
                        reportExportPrompt);
        // Iniciar el ciclo principal del menú
        runLoop(handlers);
        }



    private void runLoop(final Map<MenuOption, OperationHandler> handlers) {
        boolean running = true;

        while (running) {
            printMenu();

            final int choice = console.readInt("\n  Option: ");
            final Optional<MenuOption> option =
                    MenuOption.fromNumber(choice);

            if (option.isEmpty()) {
                console.println("  Invalid option. Please try again.");

            } else if (option.get() == MenuOption.EXIT) {
                console.println("\n  Goodbye!\n");
                running = false;

            } else {
                executeHandler(handlers, option.get());
            }
        }
    }

    private void executeHandler(
            final Map<MenuOption, OperationHandler> handlers,
            final MenuOption option) {

        try {
            handlers.get(option).handle();

        } catch (final ConstraintViolationException exception) {
            console.println("  Validation errors:");

            exception.getConstraintViolations()
                    .forEach(violation ->
                            console.println("    - " + violation.getMessage()));

        } catch (final RuntimeException exception) {
            console.println("  Unexpected error: " + exception.getMessage());
        }
    }

    private Map<MenuOption, OperationHandler> buildHandlers(
            final UserResponsePrinter userPrinter,
            final ColeccionResponsePrinter coleccionPrinter,
            final ReportExportPrompt reportExportPrompt) {

        return Map.ofEntries(
                Map.entry(MenuOption.LIST_USERS,
                        new ListUsersHandler(userController, userPrinter)),

                Map.entry(MenuOption.FIND_USER,
                        new FindUserByIdHandler(userController, console, userPrinter)),

                Map.entry(MenuOption.CREATE_USER,
                        new CreateUserHandler(userController, console, userPrinter)),

                Map.entry(MenuOption.UPDATE_USER,
                        new UpdateUserHandler(userController, console, userPrinter)),

                Map.entry(MenuOption.DELETE_USER,
                        new DeleteUserHandler(userController, console)),

                Map.entry(MenuOption.LOGIN,
                        new LoginHandler(userController, console, userPrinter)),

                Map.entry(MenuOption.LIST_COLECCIONES,
                        new ListColeccionesHandler(
                                getAllColeccionesUseCase, coleccionPrinter)),

                Map.entry(MenuOption.FIND_COLECCION,
                        new FindColeccionHandler(
                                getColeccionByNumeroUseCase, console, coleccionPrinter)),

                Map.entry(MenuOption.CREATE_COLECCION,
                        new CreateColeccionHandler(
                                createColeccionUseCase, console, coleccionPrinter)),

                Map.entry(MenuOption.UPDATE_COLECCION,
                        new UpdateColeccionHandler(
                                updateColeccionUseCase, console, coleccionPrinter)),

                Map.entry(MenuOption.DELETE_COLECCION,
                        new DeleteColeccionHandler(
                                deleteColeccionUseCase, console)),

                // Consulta 1: buscar obras por artista
                Map.entry(MenuOption.FIND_OBRAS_BY_ARTISTA,
                        new FindObrasByArtistaHandler(
                                getObrasByArtistaUseCase,
                                console,
                                reportExportPrompt)),

                // Consulta 2: buscar obras por género
                Map.entry(MenuOption.FIND_OBRAS_BY_GENERO,
                        new FindObrasByGeneroHandler(
                                getObrasByGeneroUseCase,
                                console,
                                reportExportPrompt)),

                // Consulta 3: buscar obras por año de edición
                Map.entry(MenuOption.FIND_OBRAS_BY_ANIO,
                        new FindObrasByAnioHandler(
                                getObrasByAnioUseCase,
                                console,
                                reportExportPrompt)),

                // Consulta 4: consultar detalles de una colección
                Map.entry(MenuOption.FIND_DETALLE_COLECCION,
                        new FindDetalleColeccionHandler(
                                getDetalleColeccionUseCase,
                                console,
                                reportExportPrompt)),

                // Consulta 5: consultar cantidad total de existencias
                Map.entry(MenuOption.FIND_TOTAL_EXISTENCIAS,
                        new FindTotalExistenciasHandler(
                                getTotalExistenciasUseCase,
                                console,
                                reportExportPrompt))
        );
    }

    private void printMenu() {
        console.println();
        console.println(MENU_BORDER);
        console.println("    Main Menu");
        console.println(MENU_BORDER);

        for (final MenuOption option : MenuOption.values()) {
            console.printf(
                    "    [%d] %s%n",
                    option.getNumber(),
                    option.getDescription());
        }

        console.println(MENU_BORDER);
    }
}