package com.jcaa.usersmanagement;

import com.jcaa.usersmanagement.infrastructure.config.DependencyContainer;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.UserManagementCli;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ConsoleIO;
import java.io.Console;
import java.nio.charset.Charset;
import java.util.Scanner;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class Main {

  private static final Logger log = LoggerFactory.getLogger(Main.class);

  public static void main(final String[] args) {
    log.info("Starting Users Management System...");
    final DependencyContainer container = new DependencyContainer();
    // Leer el teclado con la codificacion de la consola para que las tildes lleguen bien
    final Console systemConsole = System.console();
    final Charset inputCharset =
        systemConsole != null ? systemConsole.charset() : Charset.defaultCharset();
    try (final Scanner scanner = new Scanner(System.in, inputCharset)) {
      new UserManagementCli(
              container.userController(),
              container.reportController(),
              new ConsoleIO(scanner, System.out))
          .start();
    }
  }
}