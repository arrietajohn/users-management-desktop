package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli;

import com.jcaa.usersmanagement.domain.model.QueryReport;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.CeaQueryHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.CreateClientHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.CreateUserHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.DeleteClientHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.DeleteUserHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.FindClientByCodeHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.FindUserByIdHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.ListClientsHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.ListUsersHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.LoginHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.OperationHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.UpdateClientHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.UpdateUserHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ClientResponsePrinter;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ConsoleIO;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.QueryReportPrinter;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.UserResponsePrinter;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.menu.MenuOption;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.CeaQueryController;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.ClientController;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.UserController;
import jakarta.validation.ConstraintViolationException;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class UserManagementCli {

  private static final String BANNER =
      """
      ==========================================
           Users Management System
      ==========================================""";

  private static final String MENU_BORDER = "  ==========================================";

  private final UserController userController;
  private final ClientController clientController;
  private final CeaQueryController ceaQueryController;
  private final ConsoleIO console;

  public void start() {
    console.println(BANNER);
    final UserResponsePrinter printer = new UserResponsePrinter(console);
    final ClientResponsePrinter clientPrinter = new ClientResponsePrinter(console);
    runLoop(buildHandlers(printer, clientPrinter));
  }

  private void runLoop(final Map<MenuOption, OperationHandler> handlers) {
    boolean running = true;
    while (running) {
      printMenu();
      final int choice = console.readInt("\n  Option: ");
      final Optional<MenuOption> option = MenuOption.fromNumber(choice);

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
      final Map<MenuOption, OperationHandler> handlers, final MenuOption option) {
    try {
      handlers.get(option).handle();
    } catch (final ConstraintViolationException exception) {
      console.println("  Validation errors:");
      exception.getConstraintViolations()
          .forEach(violation -> console.println("    - " + violation.getMessage()));
    } catch (final RuntimeException exception) {
      console.println("  Unexpected error: " + exception.getMessage());
    }
  }

  private Map<MenuOption, OperationHandler> buildHandlers(
      final UserResponsePrinter printer, final ClientResponsePrinter clientPrinter) {
    final QueryReportPrinter reportPrinter = new QueryReportPrinter(console);
    return Map.ofEntries(
        Map.entry(MenuOption.LIST_USERS,  new ListUsersHandler(userController, printer)),
        Map.entry(MenuOption.FIND_USER,   new FindUserByIdHandler(userController, console, printer)),
        Map.entry(MenuOption.CREATE_USER, new CreateUserHandler(userController, console, printer)),
        Map.entry(MenuOption.UPDATE_USER, new UpdateUserHandler(userController, console, printer)),
        Map.entry(MenuOption.DELETE_USER, new DeleteUserHandler(userController, console)),
        Map.entry(MenuOption.LOGIN,       new LoginHandler(userController, console, printer)),
        Map.entry(MenuOption.LIST_CLIENTS,
            new ListClientsHandler(clientController, clientPrinter)),
        Map.entry(MenuOption.FIND_CLIENT,
            new FindClientByCodeHandler(clientController, console, clientPrinter)),
        Map.entry(MenuOption.CREATE_CLIENT,
            new CreateClientHandler(clientController, console, clientPrinter)),
        Map.entry(MenuOption.UPDATE_CLIENT,
            new UpdateClientHandler(clientController, console, clientPrinter)),
        Map.entry(MenuOption.DELETE_CLIENT, new DeleteClientHandler(clientController, console)),
        Map.entry(MenuOption.CEA_CASTINGS_BY_CLIENT,
            queryHandler(reportPrinter, () -> ceaQueryController.castingsByClient(
                console.readRequired("Codigo del cliente (ej. CLI101): ")))),
        Map.entry(MenuOption.CEA_CANDIDATES_BY_AGE_AND_GENDER,
            queryHandler(reportPrinter, () -> ceaQueryController.candidatesByAgeAndGender(
                console.readInt("Edad minima: "),
                console.readInt("Edad maxima: "),
                console.readRequired("Sexo (M, F u O): ")))),
        Map.entry(MenuOption.CEA_CLIENT_PROFITABILITY,
            queryHandler(reportPrinter, () -> ceaQueryController.clientProfitability(
                console.readRequired("Codigo del cliente (ej. CLI106): ")))),
        Map.entry(MenuOption.CEA_CANDIDATE_PERFORMANCE,
            queryHandler(reportPrinter, () -> ceaQueryController.candidatePerformance(
                console.readRequired("Codigo del candidato (ej. CAN104): ")))),
        Map.entry(MenuOption.CEA_PRESENTIAL_CASTINGS_WITH_TESTS,
            queryHandler(reportPrinter, () -> ceaQueryController.presentialCastingsWithTests(
                console.readInt("Minimo de pruebas individuales: ")))));
  }

  private OperationHandler queryHandler(
      final QueryReportPrinter reportPrinter, final Supplier<QueryReport> query) {
    return new CeaQueryHandler(query, ceaQueryController, console, reportPrinter);
  }

  private void printMenu() {
    console.println();
    console.println(MENU_BORDER);
    console.println("    Main Menu");
    console.println(MENU_BORDER);
    for (final MenuOption option : MenuOption.values()) {
      console.printf("    [%d] %s%n", option.getNumber(), option.getDescription());
    }
    console.println(MENU_BORDER);
  }
}