package com.jcaa.usersmanagement.infrastructure.config;

import com.jcaa.usersmanagement.application.port.in.CreateUserUseCase;
import com.jcaa.usersmanagement.application.port.in.report.ExecuteNinoReportUseCase;
import com.jcaa.usersmanagement.application.port.in.CreateNinoUseCase;
import com.jcaa.usersmanagement.application.port.in.DeleteUserUseCase;
import com.jcaa.usersmanagement.application.port.in.DeleteNinoUseCase;
import com.jcaa.usersmanagement.application.port.in.GetAllUsersUseCase;
import com.jcaa.usersmanagement.application.port.in.GetAllNinosUseCase;
import com.jcaa.usersmanagement.application.port.in.GetUserByIdUseCase;
import com.jcaa.usersmanagement.application.port.in.GetNinoByIdentityNumberUseCase;
import com.jcaa.usersmanagement.application.port.in.LoginUseCase;
import com.jcaa.usersmanagement.application.port.in.UpdateUserUseCase;
import com.jcaa.usersmanagement.application.port.in.UpdateNinoUseCase;
import com.jcaa.usersmanagement.application.service.CreateUserService;
import com.jcaa.usersmanagement.application.service.CreateNinoService;
import com.jcaa.usersmanagement.application.service.DeleteUserService;
import com.jcaa.usersmanagement.application.service.DeleteNinoService;
import com.jcaa.usersmanagement.application.service.EmailNotificationService;
import com.jcaa.usersmanagement.application.service.GetAllUsersService;
import com.jcaa.usersmanagement.application.service.GetAllNinosService;
import com.jcaa.usersmanagement.application.service.GetUserByIdService;
import com.jcaa.usersmanagement.application.service.GetNinoByIdentityNumberService;
import com.jcaa.usersmanagement.application.service.LoginService;
import com.jcaa.usersmanagement.application.service.UpdateUserService;
import com.jcaa.usersmanagement.application.service.UpdateNinoService;
import com.jcaa.usersmanagement.application.service.report.ExecuteNinoReportService;
import com.jcaa.usersmanagement.application.service.report.ReportExportService;
import com.jcaa.usersmanagement.application.service.report.ReportNotificationService;
import com.jcaa.usersmanagement.infrastructure.adapter.email.EmailReportNotificationAdapter;
import com.jcaa.usersmanagement.infrastructure.adapter.email.JavaMailEmailSenderAdapter;
import com.jcaa.usersmanagement.infrastructure.adapter.email.SmtpConfig;
import com.jcaa.usersmanagement.infrastructure.adapter.export.CsvReportExporterAdapter;
import com.jcaa.usersmanagement.infrastructure.adapter.export.JsonReportExporterAdapter;
import com.jcaa.usersmanagement.infrastructure.adapter.export.PdfReportExporterAdapter;
import com.jcaa.usersmanagement.infrastructure.adapter.export.XlsxReportExporterAdapter;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.config.DatabaseConfig;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.config.DatabaseConnectionFactory;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.report.NinoReportQueryMySQLAdapter;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.repository.UserRepositoryMySQL;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.repository.NinoRepositoryMySQL;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.NinoController;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.ReportController;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.UserController;
import java.util.Map;

import java.sql.Connection;
import jakarta.validation.Validator;

public final class DependencyContainer {

  private static final String DB_HOST = "db.host";
  private static final String DB_PORT = "db.port";
  private static final String DB_NAME = "db.name";
  private static final String DB_USER = "db.username";
  private static final String DB_PASSWORD = "db.password";

  private static final String SMTP_HOST = "smtp.host";
  private static final String SMTP_PORT = "smtp.port";
  private static final String SMTP_USER = "smtp.username";
  private static final String SMTP_PASSWORD = "smtp.password";
  private static final String SMTP_FROM = "smtp.from.address";
  private static final String SMTP_FROM_NAME = "smtp.from.name";

  private final UserController userController;
  private final NinoController ninoController;
  private final ReportController reportController;

  public DependencyContainer() {
    final AppProperties properties = new AppProperties();

    final Connection connection = buildDatabaseConnection(properties);
    final UserRepositoryMySQL userRepository = new UserRepositoryMySQL(connection);
    final NinoRepositoryMySQL ninoRepository = new NinoRepositoryMySQL(connection);

    final JavaMailEmailSenderAdapter emailSender =
        new JavaMailEmailSenderAdapter(buildSmtpConfig(properties));
    final EmailNotificationService emailNotification = new EmailNotificationService(emailSender);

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

    final CreateNinoUseCase createNinoUseCase =
        new CreateNinoService(ninoRepository, ninoRepository, validator);
    final UpdateNinoUseCase updateNinoUseCase =
        new UpdateNinoService(ninoRepository, ninoRepository, validator);
    final DeleteNinoUseCase deleteNinoUseCase =
        new DeleteNinoService(ninoRepository, ninoRepository, validator);
    final GetNinoByIdentityNumberUseCase getNinoByIdentityNumberUseCase =
        new GetNinoByIdentityNumberService(ninoRepository, validator);
    final GetAllNinosUseCase getAllNinosUseCase = new GetAllNinosService(ninoRepository);

    this.ninoController =
        new NinoController(
            createNinoUseCase,
            updateNinoUseCase,
            deleteNinoUseCase,
            getNinoByIdentityNumberUseCase,
            getAllNinosUseCase);

    this.userController =
        new UserController(
            createUserUseCase,
            updateUserUseCase,
            deleteUserUseCase,
            getUserByIdUseCase,
            getAllUsersUseCase,
            loginUseCase);

    final NinoReportQueryMySQLAdapter reportQuery = new NinoReportQueryMySQLAdapter(connection);
    final ExecuteNinoReportUseCase reportUseCase = new ExecuteNinoReportService(reportQuery);
    final ReportExportService reportExportService = new ReportExportService(Map.of(
        "csv", new CsvReportExporterAdapter(),
        "json", new JsonReportExporterAdapter(),
        "xlsx", new XlsxReportExporterAdapter(),
        "pdf", new PdfReportExporterAdapter()));
    final ReportNotificationService reportNotificationService =
        new ReportNotificationService(new EmailReportNotificationAdapter(emailSender, properties.get(SMTP_FROM_NAME)));
    this.reportController = new ReportController(reportUseCase, reportExportService, reportNotificationService);
  }

  public UserController userController() {
    return userController;
  }

  public NinoController ninoController() {
    return ninoController;
  }

  public ReportController reportController() {
    return reportController;
  }

  private static Connection buildDatabaseConnection(final AppProperties properties) {
    final DatabaseConfig config =
        new DatabaseConfig(
            properties.get(DB_HOST),
            properties.getInt(DB_PORT),
            properties.get(DB_NAME),
            properties.get(DB_USER),
            properties.get(DB_PASSWORD));
    return DatabaseConnectionFactory.createConnection(config);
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
