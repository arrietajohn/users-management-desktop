package com.jcaa.usersmanagement.infrastructure.config;

import com.jcaa.usersmanagement.application.service.ReportNotificationService;
import com.jcaa.usersmanagement.application.service.ReportExportService;
import com.jcaa.usersmanagement.infrastructure.adapter.export.JsonReportExporter;
import com.jcaa.usersmanagement.infrastructure.adapter.export.ExcelReportExporter;
import com.jcaa.usersmanagement.infrastructure.adapter.export.PdfReportExporter;
import com.jcaa.usersmanagement.application.port.out.ReportExporter;
import java.util.Map;
import com.jcaa.usersmanagement.application.port.out.CeaQueryPort;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.cea.CeaConnectionProvider;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.cea.CeaQueryRepositoryPostgreSQL;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.config.PostgreSQLConfig;
import com.jcaa.usersmanagement.application.port.in.CreatePersonaUseCase;
import com.jcaa.usersmanagement.application.port.in.DeletePersonaUseCase;
import com.jcaa.usersmanagement.application.port.in.GetAllPersonasUseCase;
import com.jcaa.usersmanagement.application.port.in.GetPersonaByIdUseCase;
import com.jcaa.usersmanagement.application.port.in.UpdatePersonaUseCase;
import com.jcaa.usersmanagement.application.port.in.CreateUserUseCase;
import com.jcaa.usersmanagement.application.port.in.DeleteUserUseCase;
import com.jcaa.usersmanagement.application.port.in.GetAllUsersUseCase;
import com.jcaa.usersmanagement.application.port.in.GetUserByIdUseCase;
import com.jcaa.usersmanagement.application.port.in.LoginUseCase;
import com.jcaa.usersmanagement.application.port.in.UpdateUserUseCase;
import com.jcaa.usersmanagement.application.service.CreatePersonaService;
import com.jcaa.usersmanagement.application.service.DeletePersonaService;
import com.jcaa.usersmanagement.application.service.GetAllPersonasService;
import com.jcaa.usersmanagement.application.service.GetPersonaByIdService;
import com.jcaa.usersmanagement.application.service.UpdatePersonaService;
import com.jcaa.usersmanagement.application.service.CreateUserService;
import com.jcaa.usersmanagement.application.service.DeleteUserService;
import com.jcaa.usersmanagement.application.service.EmailNotificationService;
import com.jcaa.usersmanagement.application.service.GetAllUsersService;
import com.jcaa.usersmanagement.application.service.GetUserByIdService;
import com.jcaa.usersmanagement.application.service.LoginService;
import com.jcaa.usersmanagement.application.service.UpdateUserService;
import com.jcaa.usersmanagement.infrastructure.adapter.email.JavaMailEmailSenderAdapter;
import com.jcaa.usersmanagement.infrastructure.adapter.email.SmtpConfig;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.config.DatabaseConfig;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.config.DatabaseConnectionFactory;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.repository.PersonaRepositoryMySQL;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.repository.UserRepositoryMySQL;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.PersonaController;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.UserController;
import jakarta.validation.Validator;
import java.sql.Connection;

public final class DependencyContainer {

  private static final String DB_HOST = "db.host";
  private static final String DB_PORT = "db.port";
  private static final String DB_NAME = "db.name";
  private static final String DB_USER = "db.username";
  private static final String DB_PASSWORD = "db.password";
  private static final String CEA_DB_HOST = "cea.db.host";
  private static final String CEA_DB_PORT = "cea.db.port";
  private static final String CEA_DB_NAME = "cea.db.name";
  private static final String CEA_DB_USER = "cea.db.username";
  private static final String CEA_DB_PASSWORD = "cea.db.password";
  private static final String CEA_DB_SSLMODE = "cea.db.sslmode";

  private static final String SMTP_HOST = "smtp.host";
  private static final String SMTP_PORT = "smtp.port";
  private static final String SMTP_USER = "smtp.username";
  private static final String SMTP_PASSWORD = "smtp.password";
  private static final String SMTP_FROM = "smtp.from.address";
  private static final String SMTP_FROM_NAME = "smtp.from.name";

  private final UserController userController;
  private final PersonaController personaController;
  private final ReportExportService reportExportService;
  private final ReportNotificationService reportNotificationService;


  public DependencyContainer() {
    final AppProperties properties = new AppProperties();
    final Connection connection = buildDatabaseConnection(properties);
    final UserRepositoryMySQL userRepository = new UserRepositoryMySQL(connection);

    final JavaMailEmailSenderAdapter emailSender =
            new JavaMailEmailSenderAdapter(buildSmtpConfig(properties));
    final EmailNotificationService emailNotification = new EmailNotificationService(emailSender);
    final ReportNotificationService reportNotification =
            new ReportNotificationService(emailSender);

    this.reportNotificationService = reportNotification;
    final Validator validator = ValidatorProvider.buildValidator();

    // Casos de uso de User: se conserva la implementacion original.
    final CreateUserUseCase createUserUseCase =
            new CreateUserService(userRepository, userRepository, emailNotification, validator);
    final UpdateUserUseCase updateUserUseCase =
            new UpdateUserService(
                    userRepository, userRepository, userRepository, emailNotification, validator);
    final DeleteUserUseCase deleteUserUseCase =
            new DeleteUserService(userRepository, userRepository, validator);
    final GetUserByIdUseCase getUserByIdUseCase =
            new GetUserByIdService(userRepository, validator);
    final GetAllUsersUseCase getAllUsersUseCase =
            new GetAllUsersService(userRepository);
    final LoginUseCase loginUseCase =
            new LoginService(userRepository, validator);


    this.userController =
            new UserController(
                    createUserUseCase,
                    updateUserUseCase,
                    deleteUserUseCase,
                    getUserByIdUseCase,
                    getAllUsersUseCase,
                    loginUseCase);

    // Casos de uso de Persona: persistencia relacional mediante MySQL.
    final PersonaRepositoryMySQL personaRepository = new PersonaRepositoryMySQL(connection);

    final CreatePersonaUseCase createPersonaUseCase =
            new CreatePersonaService(personaRepository, personaRepository, validator);
    final UpdatePersonaUseCase updatePersonaUseCase =
            new UpdatePersonaService(personaRepository, personaRepository, validator);
    final DeletePersonaUseCase deletePersonaUseCase =
            new DeletePersonaService(personaRepository, personaRepository, validator);
    final GetPersonaByIdUseCase getPersonaByIdUseCase =
            new GetPersonaByIdService(personaRepository, validator);
    final GetAllPersonasUseCase getAllPersonasUseCase =
            new GetAllPersonasService(personaRepository);

    this.personaController =
            new PersonaController(
                    createPersonaUseCase,
                    updatePersonaUseCase,
                    deletePersonaUseCase,
                    getPersonaByIdUseCase,
                    getAllPersonasUseCase);

    // Estrategias de exportaciÃ³n de reportes CEA.
    final Map<String, ReportExporter> exporters = Map.of(
            "json", new JsonReportExporter(),
            "excel", new ExcelReportExporter(),
            "xlsx", new ExcelReportExporter(),
            "pdf", new PdfReportExporter()
    );

    this.reportExportService = new ReportExportService(exporters);
  }

  public UserController userController() {
    return userController;
  }

  public PersonaController personaController() {
    return personaController;
  }

  public ReportExportService reportExportService() {
    return reportExportService;
  }

  public ReportNotificationService reportNotificationService() {
    return reportNotificationService;
  }

  public PostgreSQLConfig ceaDatabaseConfig() {
    return buildPostgreSQLConfig(new AppProperties());
  }

  public CeaQueryPort ceaQueryPort() {
    return new CeaQueryRepositoryPostgreSQL(
            new CeaConnectionProvider(ceaDatabaseConfig())
    );
  }

  private static Connection buildDatabaseConnection(final AppProperties properties) {
    final DatabaseConfig config =
            new DatabaseConfig(
                    properties.getEnvOrProperty("MYSQL_DB_HOST", DB_HOST),
                    Integer.parseInt(properties.getEnvOrProperty("MYSQL_DB_PORT", DB_PORT)),
                    properties.getEnvOrProperty("MYSQL_DB_NAME", DB_NAME),
                    properties.getEnvOrProperty("MYSQL_DB_USERNAME", DB_USER),
                    properties.getEnvOrProperty("MYSQL_DB_PASSWORD", DB_PASSWORD));

    return DatabaseConnectionFactory.createConnection(config);
}

  private static PostgreSQLConfig buildPostgreSQLConfig(
        final AppProperties properties) {

    return new PostgreSQLConfig(
            properties.get(CEA_DB_HOST),
            properties.getInt(CEA_DB_PORT),
            properties.get(CEA_DB_NAME),
            properties.getEnvOrProperty(
                    "CEA_DB_USERNAME",
                    CEA_DB_USER
            ),
            properties.getEnvOrProperty(
                    "CEA_DB_PASSWORD",
                    CEA_DB_PASSWORD
            ),
            properties.get(CEA_DB_SSLMODE)
    );
}

  private static SmtpConfig buildSmtpConfig(final AppProperties properties) {
    return new SmtpConfig(
            properties.get(SMTP_HOST),
            properties.getInt(SMTP_PORT),
            properties.getEnvOrProperty("SMTP_USERNAME", SMTP_USER),
            properties.getEnvOrProperty("SMTP_PASSWORD", SMTP_PASSWORD),
            properties.getEnvOrProperty("SMTP_FROM_ADDRESS", SMTP_FROM),
            properties.getEnvOrProperty("SMTP_FROM_NAME", SMTP_FROM_NAME)
    );
  }
}

