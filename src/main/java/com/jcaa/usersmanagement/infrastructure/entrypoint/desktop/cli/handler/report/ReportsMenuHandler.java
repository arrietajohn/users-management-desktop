package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.report;

import com.jcaa.usersmanagement.application.service.dto.report.ReportResult;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.OperationHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ConsoleIO;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ReportResponsePrinter;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.ReportController;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public final class ReportsMenuHandler implements OperationHandler {
  private final ReportController controller;
  private final ConsoleIO console;
  private final ReportResponsePrinter printer;

  public ReportsMenuHandler(final ReportController controller, final ConsoleIO console, final ReportResponsePrinter printer) {
    this.controller = controller;
    this.console = console;
    this.printer = printer;
  }

  @Override
  public void handle() {
    boolean back = false;
    while (!back) {
      console.println();
      console.println("  --- CEA Reports ---");
      console.println("  [1] Q1 Active children");
      console.println("  [2] Q2 Discharged by date range");
      console.println("  [3] Q3 Follow-ups by child (JOIN)");
      console.println("  [4] Q4 Children by professional (AGG/JOIN)");
      console.println("  [5] Q5 Admissions summary by year (AGG)");
      console.println("  [0] Back");
      final int option = console.readInt("  Option: ");
      try {
        switch (option) {
          case 1 -> runReport(controller.activeNinos());
          case 2 -> runReport(q2());
          case 3 -> runReport(controller.followUpsByNino(console.readRequired("  Identity number: ")));
          case 4 -> runReport(controller.ninosByProfessional(console.readRequired("  Professional name: ")));
          case 5 -> runReport(controller.admissionSummaryByYear());
          case 0 -> back = true;
          default -> console.println("  Invalid option.");
        }
      } catch (final DateTimeParseException e) {
        console.println("  Invalid date format. Use YYYY-MM-DD.");
      } catch (final Exception e) {
        console.println("  Report error: " + root(e));
        console.println("  You can return to menu and retry.");
      }
    }
  }

  private ReportResult q2() {
    final LocalDate from = LocalDate.parse(console.readRequired("  From (YYYY-MM-DD): "));
    final LocalDate to = LocalDate.parse(console.readRequired("  To   (YYYY-MM-DD): "));
    return controller.dischargedBetween(from, to);
  }

  private void runReport(final ReportResult report) {
    printer.print(report);
    final String export = console.readOptional("  Export report? (y/n): ");
    if (!export.equalsIgnoreCase("y")) return;
    final String format = console.readRequired("  Format (json/xlsx/pdf/csv): ").trim().toLowerCase();
    final String defaultName = "reports/" + report.code() + "-" + System.currentTimeMillis() + "." + format;
    final String out = console.readOptional("  Output path [" + defaultName + "]: ");
    final String path = out.isBlank() ? defaultName : out;
    try {
      final var res = controller.export(report, format, path);
      console.println("  Exported: " + res.path() + " (" + res.records() + " records)");
      notify(report, format);
    } catch (final Exception e) {
      console.println("  Export failed: " + root(e));
    }
  }

  private void notify(final ReportResult report, final String format) {
    final String send = console.readOptional("  Send email notification? (y/n): ");
    if (!send.equalsIgnoreCase("y")) return;
    final String to = console.readRequired("  Recipient email: ");
    try {
      controller.notify(report, format, to);
      console.println("  Notification sent to " + to);
    } catch (final Exception e) {
      console.println("  Export completed, but notification failed: " + root(e));
    }
  }

  private static String root(final Throwable t) {
    Throwable c = t;
    while (c.getCause() != null) c = c.getCause();
    return c.getMessage() == null ? c.toString() : c.getMessage();
  }
}
