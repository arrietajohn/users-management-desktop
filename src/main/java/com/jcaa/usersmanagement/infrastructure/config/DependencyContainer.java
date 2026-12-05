package com.jcaa.usersmanagement.infrastructure.config;

import com.jcaa.usersmanagement.application.port.in.CreateUserUseCase;
import com.jcaa.usersmanagement.application.port.in.ExportReportUseCase;
import com.jcaa.usersmanagement.application.port.in.NotifyReportUseCase;
import com.jcaa.usersmanagement.application.port.in.RunCeaQueryUseCase;
import com.jcaa.usersmanagement.application.port.in.DeleteUserUseCase;
import com.jcaa.usersmanagement.application.port.in.GetAllUsersUseCase;
import com.jcaa.usersmanagement.application.port.in.GetUserByIdUseCase;
import com.jcaa.usersmanagement.application.port.in.LoginUseCase;
import com.jcaa.usersmanagement.application.port.in.UpdateUserUseCase;
import com.jcaa.usersmanagement.application.service.CreateUserService;
import com.jcaa.usersmanagement.application.service.DeleteUserService;
import com.jcaa.usersmanagement.application.service.EmailNotificationService;
import com.jcaa.usersmanagement.application.service.ExportReportService;
import com.jcaa.usersmanagement.application.service.ReportNotificationService;
import com.jcaa.usersmanagement.application.service.RunCeaQueryService;
import com.jcaa.usersmanagement.application.service.GetAllUsersService;
import com.jcaa.usersmanagement.application.service.GetUserByIdService;
import com.jcaa.usersmanagement.application.service.LoginService;
import com.jcaa.usersmanagement.application.service.UpdateUserService;
import com.jcaa.usersmanagement.infrastructure.adapter.email.JavaMailEmailSenderAdapter;
import com.jcaa.usersmanagement.infrastructure.adapter.export.ExcelReportExporter;
import com.jcaa.usersmanagement.infrastructure.adapter.export.JsonReportExporter;
import com.jcaa.usersmanagement.infrastructure.adapter.export.PdfReportExporter;
import com.jcaa.usersmanagement.infrastructure.adapter.email.SmtpConfig;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.config.DatabaseConfig;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.config.DatabaseConnectionFactory;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.report.CeaQueryRepositoryMySQL;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.report.DriverManagerConnectionProvider;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.repository.UserRepositoryMySQL;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.ReportController;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.UserController;

import java.nio.file.Path;
import java.sql.Connection;
import java.util.List;
import jakarta.validation.Validator;

public final class DependencyContainer {

  private static final String DB_HOST = "db.host";
  private static final String DB_PORT = "db.port";
  private static final String DB_NAME = "db.name";
  private static final String DB_USER = "db.username";
  private static final String DB_PASSWORD = "db.password";
  private static final String DB_SSL_MODE = "db.ssl.mode";

  private static final String SMTP_HOST = "smtp.host";
  private static final String SMTP_PORT = "smtp.port";
  private static final String SMTP_USER = "smtp.username";
  private static final String SMTP_PASSWORD = "smtp.password";
  private static final String SMTP_FROM = "smtp.from.address";
  private static final String SMTP_FROM_NAME = "smtp.from.name";

  private static final String DB_TIMEOUT = "db.connect.timeout.ms";
  private static final String REPORT_DIR = "report.output.dir";
  private static final String REPORT_TO = "report.notify.to";
  private static final String REPORT_TO_NAME = "report.notify.name";

  private final UserController userController;
  private final ReportController reportController;

  public DependencyContainer() {
    final AppProperties properties = new AppProperties();

    final DatabaseConfig databaseConfig = buildDatabaseConfig(properties);
    final Connection connection = DatabaseConnectionFactory.createConnection(databaseConfig);
    final UserRepositoryMySQL userRepository = new UserRepositoryMySQL(connection);

    final JavaMailEmailSenderAdapter emailSender =
        new JavaMailEmailSenderAdapter(buildSmtpConfig(properties));
    final EmailNotificationService emailNotification = new EmailNotificationService(emailSender);

    // Construir Validator para las validaciones en la capa de aplicación
    final Validator validator = ValidatorProvider.buildValidator();

    final CreateUserUseCase createUserUseCase =
        new CreateUserService(userRepository, userRepository, emailNotification, validator);
    final UpdateUserUseCase updateUserUseCase =
        new UpdateUserService(userRepository, userRepository, userRepository, emailNotification, validator);
    final DeleteUserUseCase deleteUserUseCase =
        new DeleteUserService(userRepository, userRepository, validator);
    final GetUserByIdUseCase getUserByIdUseCase = new GetUserByIdService(userRepository, validator);
    final GetAllUsersUseCase getAllUsersUseCase = new GetAllUsersService(userRepository);
    final LoginUseCase loginUseCase = new LoginService(userRepository, validator);

    this.userController =
        new UserController(
            createUserUseCase,
            updateUserUseCase,
            deleteUserUseCase,
            getUserByIdUseCase,
            getAllUsersUseCase,
            loginUseCase);

    // Reportes del CEA 23: consultas JDBC, exportacion (Strategy) y notificacion SMTP
    final CeaQueryRepositoryMySQL ceaQueryRepository =
        new CeaQueryRepositoryMySQL(
            new DriverManagerConnectionProvider(
                databaseConfig, Integer.parseInt(properties.getOrDefault(DB_TIMEOUT, "6000"))));
    final RunCeaQueryUseCase runCeaQueryUseCase = new RunCeaQueryService(ceaQueryRepository);
    final ExportReportUseCase exportReportUseCase =
        new ExportReportService(
            List.of(new JsonReportExporter(), new ExcelReportExporter(), new PdfReportExporter()),
            Path.of(properties.getOrDefault(REPORT_DIR, "reportes")));
    final NotifyReportUseCase notifyReportUseCase =
        new ReportNotificationService(
            emailSender,
            properties.getOrDefault(REPORT_TO, properties.get(SMTP_FROM)),
            properties.getOrDefault(REPORT_TO_NAME, "Equipo de prueba"));
    this.reportController =
        new ReportController(runCeaQueryUseCase, exportReportUseCase, notifyReportUseCase);
  }

  public ReportController reportController() {
    return reportController;
  }

  public UserController userController() {
    return userController;
  }

  private static DatabaseConfig buildDatabaseConfig(final AppProperties properties) {
    return new DatabaseConfig(
            properties.get(DB_HOST),
            properties.getInt(DB_PORT),
            properties.get(DB_NAME),
            properties.get(DB_USER),
            properties.get(DB_PASSWORD),
            properties.getOrDefault(DB_SSL_MODE, "DISABLED"));
  }

  private static SmtpConfig buildSmtpConfig(final AppProperties properties) {
    return new SmtpConfig(
        properties.get(SMTP_HOST),
        properties.getInt(SMTP_PORT),
        properties.get(SMTP_USER),
        properties.get(SMTP_PASSWORD),
        properties.get(SMTP_FROM),
        properties.get(SMTP_FROM_NAME));
  }
}
