package com.jcaa.usersmanagement.infrastructure.config;

import com.jcaa.usersmanagement.application.port.in.CreateClientUseCase;
import com.jcaa.usersmanagement.application.port.in.CreateUserUseCase;
import com.jcaa.usersmanagement.application.port.in.DeleteClientUseCase;
import com.jcaa.usersmanagement.application.port.in.DeleteUserUseCase;
import com.jcaa.usersmanagement.application.port.in.ExportQueryReportUseCase;
import com.jcaa.usersmanagement.application.port.in.GetAllClientsUseCase;
import com.jcaa.usersmanagement.application.port.in.GetAllUsersUseCase;
import com.jcaa.usersmanagement.application.port.in.GetClientByCodeUseCase;
import com.jcaa.usersmanagement.application.port.in.GetUserByIdUseCase;
import com.jcaa.usersmanagement.application.port.in.LoginUseCase;
import com.jcaa.usersmanagement.application.port.in.UpdateClientUseCase;
import com.jcaa.usersmanagement.application.port.in.UpdateUserUseCase;
import com.jcaa.usersmanagement.application.port.out.DeleteClientPort;
import com.jcaa.usersmanagement.application.port.out.DeleteUserPort;
import com.jcaa.usersmanagement.application.port.out.GetAllClientsPort;
import com.jcaa.usersmanagement.application.port.out.GetAllUsersPort;
import com.jcaa.usersmanagement.application.port.out.GetClientByCodePort;
import com.jcaa.usersmanagement.application.port.out.GetUserByEmailPort;
import com.jcaa.usersmanagement.application.port.out.GetUserByIdPort;
import com.jcaa.usersmanagement.application.port.out.ReportExporterPort;
import com.jcaa.usersmanagement.application.port.out.SaveClientPort;
import com.jcaa.usersmanagement.application.port.out.SaveUserPort;
import com.jcaa.usersmanagement.application.port.out.UpdateClientPort;
import com.jcaa.usersmanagement.application.port.out.UpdateUserPort;
import com.jcaa.usersmanagement.application.service.CreateClientService;
import com.jcaa.usersmanagement.application.service.CreateUserService;
import com.jcaa.usersmanagement.application.service.DeleteClientService;
import com.jcaa.usersmanagement.application.service.DeleteUserService;
import com.jcaa.usersmanagement.application.service.EmailNotificationService;
import com.jcaa.usersmanagement.application.service.ExportQueryReportService;
import com.jcaa.usersmanagement.application.service.FilterCandidatesByAgeAndGenderService;
import com.jcaa.usersmanagement.application.service.GetCandidatePerformanceService;
import com.jcaa.usersmanagement.application.service.GetCastingsByClientService;
import com.jcaa.usersmanagement.application.service.GetClientProfitabilityService;
import com.jcaa.usersmanagement.application.service.GetPresentialCastingsWithTestsService;
import com.jcaa.usersmanagement.application.service.GetAllClientsService;
import com.jcaa.usersmanagement.application.service.GetAllUsersService;
import com.jcaa.usersmanagement.application.service.GetClientByCodeService;
import com.jcaa.usersmanagement.application.service.GetUserByIdService;
import com.jcaa.usersmanagement.application.service.LoginService;
import com.jcaa.usersmanagement.application.service.UpdateClientService;
import com.jcaa.usersmanagement.application.service.UpdateUserService;
import com.jcaa.usersmanagement.infrastructure.adapter.email.JavaMailEmailSenderAdapter;
import com.jcaa.usersmanagement.infrastructure.adapter.email.SmtpConfig;
import com.jcaa.usersmanagement.infrastructure.adapter.export.ExcelReportExporter;
import com.jcaa.usersmanagement.infrastructure.adapter.export.JsonReportExporter;
import com.jcaa.usersmanagement.infrastructure.adapter.export.LocalExportFileStorage;
import com.jcaa.usersmanagement.infrastructure.adapter.export.PdfReportExporter;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.config.DatabaseConfig;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.config.DatabaseConnectionFactory;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.config.DatabaseEngine;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.repository.CeaQueryRepositoryJdbc;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.repository.ClientRepositoryPostgreSql;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.repository.ClientRepositorySqlServer;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.repository.UserRepositoryPostgreSql;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.repository.UserRepositorySqlServer;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.CeaQueryController;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.ClientController;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.UserController;

import java.sql.Connection;
import java.nio.file.Path;
import java.time.Clock;
import java.util.List;
import jakarta.validation.Validator;

public final class DependencyContainer {

  private static final String DB_ENGINE = "db.engine";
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

  private static final String EXPORT_DIRECTORY = "export.directory";

  private final UserController userController;
  private final ClientController clientController;
  private final CeaQueryController ceaQueryController;

  public DependencyContainer() {
    final AppProperties properties = new AppProperties();

    final DatabaseEngine engine = DatabaseEngine.fromString(properties.get(DB_ENGINE));
    final Connection connection = buildDatabaseConnection(engine, properties);

    final JavaMailEmailSenderAdapter emailSender =
        new JavaMailEmailSenderAdapter(buildSmtpConfig(properties));
    final EmailNotificationService emailNotification = new EmailNotificationService(emailSender);

    // Construir Validator para las validaciones en la capa de aplicación
    final Validator validator = ValidatorProvider.buildValidator();

    // El motor elegido en db.engine decide que adaptadores de salida se conectan a los puertos.
    if (engine == DatabaseEngine.POSTGRESQL) {
      this.userController =
          buildUserController(
              new UserRepositoryPostgreSql(connection), emailNotification, validator);
      this.clientController =
          buildClientController(new ClientRepositoryPostgreSql(connection), validator);
    } else {
      this.userController =
          buildUserController(
              new UserRepositorySqlServer(connection), emailNotification, validator);
      this.clientController =
          buildClientController(new ClientRepositorySqlServer(connection), validator);
    }

    // Las consultas del CEA usan SQL estandar, por eso un solo adaptador sirve para ambos motores.
    this.ceaQueryController =
        buildCeaQueryController(
            new CeaQueryRepositoryJdbc(connection, Clock.systemDefaultZone()),
            buildExportUseCase(properties),
            validator);
  }

  public UserController userController() {
    return userController;
  }

  public ClientController clientController() {
    return clientController;
  }

  public CeaQueryController ceaQueryController() {
    return ceaQueryController;
  }

  private static CeaQueryController buildCeaQueryController(
      final CeaQueryRepositoryJdbc ceaQueryRepository,
      final ExportQueryReportUseCase exportUseCase,
      final Validator validator) {
    return new CeaQueryController(
        new GetCastingsByClientService(ceaQueryRepository, validator),
        new FilterCandidatesByAgeAndGenderService(
            ceaQueryRepository, validator, Clock.systemDefaultZone()),
        new GetClientProfitabilityService(ceaQueryRepository, validator),
        new GetCandidatePerformanceService(ceaQueryRepository, validator),
        new GetPresentialCastingsWithTestsService(ceaQueryRepository, validator),
        exportUseCase);
  }

  // Patron Strategy: una estrategia por formato; el servicio elige la del formato pedido.
  private static ExportQueryReportUseCase buildExportUseCase(final AppProperties properties) {
    final List<ReportExporterPort> exporters =
        List.of(new JsonReportExporter(), new ExcelReportExporter(), new PdfReportExporter());
    return new ExportQueryReportService(
        exporters,
        new LocalExportFileStorage(Path.of(properties.get(EXPORT_DIRECTORY))),
        Clock.systemDefaultZone());
  }

  private static <R extends
          SaveUserPort & UpdateUserPort & GetUserByIdPort & GetUserByEmailPort & GetAllUsersPort
              & DeleteUserPort>
      UserController buildUserController(
          final R userRepository,
          final EmailNotificationService emailNotification,
          final Validator validator) {
    final CreateUserUseCase createUserUseCase =
        new CreateUserService(userRepository, userRepository, emailNotification, validator);
    final UpdateUserUseCase updateUserUseCase =
        new UpdateUserService(userRepository, userRepository, userRepository, emailNotification, validator);
    final DeleteUserUseCase deleteUserUseCase =
        new DeleteUserService(userRepository, userRepository, validator);
    final GetUserByIdUseCase getUserByIdUseCase = new GetUserByIdService(userRepository, validator);
    final GetAllUsersUseCase getAllUsersUseCase = new GetAllUsersService(userRepository);
    final LoginUseCase loginUseCase = new LoginService(userRepository, validator);

    return new UserController(
        createUserUseCase,
        updateUserUseCase,
        deleteUserUseCase,
        getUserByIdUseCase,
        getAllUsersUseCase,
        loginUseCase);
  }

  private static <R extends
          SaveClientPort & UpdateClientPort & GetClientByCodePort & GetAllClientsPort
              & DeleteClientPort>
      ClientController buildClientController(final R clientRepository, final Validator validator) {
    final CreateClientUseCase createClientUseCase =
        new CreateClientService(clientRepository, clientRepository, validator);
    final UpdateClientUseCase updateClientUseCase =
        new UpdateClientService(clientRepository, clientRepository, validator);
    final DeleteClientUseCase deleteClientUseCase =
        new DeleteClientService(clientRepository, clientRepository, validator);
    final GetClientByCodeUseCase getClientByCodeUseCase =
        new GetClientByCodeService(clientRepository, validator);
    final GetAllClientsUseCase getAllClientsUseCase = new GetAllClientsService(clientRepository);

    return new ClientController(
        createClientUseCase,
        updateClientUseCase,
        deleteClientUseCase,
        getClientByCodeUseCase,
        getAllClientsUseCase);
  }

  private static Connection buildDatabaseConnection(
      final DatabaseEngine engine, final AppProperties properties) {
    final DatabaseConfig config =
        new DatabaseConfig(
            engine,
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
