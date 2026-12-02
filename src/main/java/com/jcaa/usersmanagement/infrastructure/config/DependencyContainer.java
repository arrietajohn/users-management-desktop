package com.jcaa.usersmanagement.infrastructure.config;

import java.sql.Connection;
import java.util.List;

import com.jcaa.usersmanagement.application.port.in.CreateColeccionUseCase;
import com.jcaa.usersmanagement.application.port.in.CreateUserUseCase;
import com.jcaa.usersmanagement.application.port.in.DeleteColeccionUseCase;
import com.jcaa.usersmanagement.application.port.in.DeleteUserUseCase;
import com.jcaa.usersmanagement.application.port.in.GetAllColeccionesUseCase;
import com.jcaa.usersmanagement.application.port.in.GetAllUsersUseCase;
import com.jcaa.usersmanagement.application.port.in.GetColeccionByNumeroUseCase;
import com.jcaa.usersmanagement.application.port.in.GetDetalleColeccionUseCase;
import com.jcaa.usersmanagement.application.port.in.GetObrasByAnioUseCase;
import com.jcaa.usersmanagement.application.port.in.GetObrasByArtistaUseCase;
import com.jcaa.usersmanagement.application.port.in.GetObrasByGeneroUseCase;
import com.jcaa.usersmanagement.application.port.in.GetTotalExistenciasUseCase;
import com.jcaa.usersmanagement.application.port.in.GetUserByIdUseCase;
import com.jcaa.usersmanagement.application.port.in.LoginUseCase;
import com.jcaa.usersmanagement.application.port.in.UpdateColeccionUseCase;
import com.jcaa.usersmanagement.application.port.in.UpdateUserUseCase;
import com.jcaa.usersmanagement.application.port.out.EmailSenderPort;
import com.jcaa.usersmanagement.application.port.out.ReportExporterPort;
import com.jcaa.usersmanagement.application.service.CreateColeccionService;
import com.jcaa.usersmanagement.application.service.CreateUserService;
import com.jcaa.usersmanagement.application.service.DeleteColeccionService;
import com.jcaa.usersmanagement.application.service.DeleteUserService;
import com.jcaa.usersmanagement.application.service.EmailNotificationService;
import com.jcaa.usersmanagement.application.service.ExportReportService;
import com.jcaa.usersmanagement.application.service.GetAllColeccionesService;
import com.jcaa.usersmanagement.application.service.GetAllUsersService;
import com.jcaa.usersmanagement.application.service.GetColeccionByNumeroService;
import com.jcaa.usersmanagement.application.service.GetDetalleColeccionService;
import com.jcaa.usersmanagement.application.service.GetObrasByAnioService;
import com.jcaa.usersmanagement.application.service.GetObrasByArtistaService;
import com.jcaa.usersmanagement.application.service.GetObrasByGeneroService;
import com.jcaa.usersmanagement.application.service.GetTotalExistenciasService;
import com.jcaa.usersmanagement.application.service.GetUserByIdService;
import com.jcaa.usersmanagement.application.service.LoginService;
import com.jcaa.usersmanagement.application.service.ReportNotificationService;
import com.jcaa.usersmanagement.application.service.UpdateColeccionService;
import com.jcaa.usersmanagement.application.service.UpdateUserService;
import com.jcaa.usersmanagement.infrastructure.adapter.email.JavaMailEmailSenderAdapter;
import com.jcaa.usersmanagement.infrastructure.adapter.email.SmtpConfig;
import com.jcaa.usersmanagement.infrastructure.adapter.export.ExcelReportExporterAdapter;
import com.jcaa.usersmanagement.infrastructure.adapter.export.JsonReportExporterAdapter;
import com.jcaa.usersmanagement.infrastructure.adapter.export.PdfReportExporterAdapter;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.config.DatabaseConfig;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.config.DatabaseConnectionFactory;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.repository.AlbumMusicalQueryRepositoryMySQL;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.repository.ColeccionRepositoryInMemory;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.repository.UserRepositoryMySQL;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.UserController;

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

    // Consulta 4: detalles y precio total de una colección
    private final GetDetalleColeccionUseCase getDetalleColeccionUseCase;

    // Consulta 5: cantidad total de CD y colecciones
    private final GetTotalExistenciasUseCase getTotalExistenciasUseCase;

    // Servicio de exportación de reportes
    private final ExportReportService exportReportService;

    // Servicio de notificación de reportes
    private final ReportNotificationService reportNotificationService;

    public DependencyContainer() {
        final AppProperties properties = new AppProperties();

        final Connection connection = buildDatabaseConnection(properties);

        final UserRepositoryMySQL userRepository =
                new UserRepositoryMySQL(connection);

        // Repositorio compartido para las consultas del álbum musical
        final AlbumMusicalQueryRepositoryMySQL albumMusicalQueryRepository =
                new AlbumMusicalQueryRepositoryMySQL(connection);

        // Configurar consulta 1: obras por artista
        this.getObrasByArtistaUseCase =
                new GetObrasByArtistaService(albumMusicalQueryRepository);

        // Configurar consulta 2: obras por género
        this.getObrasByGeneroUseCase =
                new GetObrasByGeneroService(albumMusicalQueryRepository);

        // Configurar consulta 3: obras por año de edición
        this.getObrasByAnioUseCase =
                new GetObrasByAnioService(albumMusicalQueryRepository);

        // Configurar consulta 4: detalles de una colección
        this.getDetalleColeccionUseCase =
                new GetDetalleColeccionService(albumMusicalQueryRepository);

        // Configurar consulta 5: cantidad total de existencias
        this.getTotalExistenciasUseCase =
                new GetTotalExistenciasService(albumMusicalQueryRepository);

        // Configurar los adaptadores de exportación
        final List<ReportExporterPort> reportExporters = List.of(
                new JsonReportExporterAdapter(),
                new ExcelReportExporterAdapter(),
                new PdfReportExporterAdapter()
        );

        // Crear el servicio de exportación con los tres formatos disponibles
        this.exportReportService = new ExportReportService(reportExporters);

        final EmailSenderPort emailSender =
                new JavaMailEmailSenderAdapter(buildSmtpConfig(properties));

        // Notificaciones existentes para usuarios
        final EmailNotificationService emailNotification =
                new EmailNotificationService(emailSender);

        // Notificaciones de generación de reportes
        this.reportNotificationService =
                new ReportNotificationService(emailSender);

        // Construir Validator para las validaciones en la capa de aplicación
        final Validator validator = ValidatorProvider.buildValidator();

        // Crear el repositorio compartido en memoria para Coleccion
        final ColeccionRepositoryInMemory coleccionRepository =
                new ColeccionRepositoryInMemory();

        // Configurar los casos de uso de Coleccion
        this.createColeccionUseCase =
                new CreateColeccionService(coleccionRepository, validator);

        this.getColeccionByNumeroUseCase =
                new GetColeccionByNumeroService(coleccionRepository, validator);

        this.updateColeccionUseCase =
                new UpdateColeccionService(
                        coleccionRepository, coleccionRepository, validator);

        this.deleteColeccionUseCase =
                new DeleteColeccionService(
                        coleccionRepository, coleccionRepository, validator);

        this.getAllColeccionesUseCase =
                new GetAllColeccionesService(coleccionRepository);

        final CreateUserUseCase createUserUseCase =
                new CreateUserService(
                        userRepository, userRepository, emailNotification, validator);

        final UpdateUserUseCase updateUserUseCase =
                new UpdateUserService(
                        userRepository, userRepository, userRepository,
                        emailNotification, validator);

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
    }

    public UserController userController() {
        return userController;
    }

    public CreateColeccionUseCase createColeccionUseCase() {
        return createColeccionUseCase;
    }

    public GetColeccionByNumeroUseCase getColeccionByNumeroUseCase() {
        return getColeccionByNumeroUseCase;
    }

    public UpdateColeccionUseCase updateColeccionUseCase() {
        return updateColeccionUseCase;
    }

    public DeleteColeccionUseCase deleteColeccionUseCase() {
        return deleteColeccionUseCase;
    }

    public GetAllColeccionesUseCase getAllColeccionesUseCase() {
        return getAllColeccionesUseCase;
    }

    // Acceso al caso de uso de la consulta 1
    public GetObrasByArtistaUseCase getObrasByArtistaUseCase() {
        return getObrasByArtistaUseCase;
    }

    // Acceso al caso de uso de la consulta 2
    public GetObrasByGeneroUseCase getObrasByGeneroUseCase() {
        return getObrasByGeneroUseCase;
    }

    // Acceso al caso de uso de la consulta 3
    public GetObrasByAnioUseCase getObrasByAnioUseCase() {
        return getObrasByAnioUseCase;
    }

    // Acceso al caso de uso de la consulta 4
    public GetDetalleColeccionUseCase getDetalleColeccionUseCase() {
        return getDetalleColeccionUseCase;
    }

    // Acceso al caso de uso de la consulta 5
    public GetTotalExistenciasUseCase getTotalExistenciasUseCase() {
        return getTotalExistenciasUseCase;
    }

    // Acceso al servicio de exportación de reportes
    public ExportReportService exportReportService() {
        return exportReportService;
    }

    public ReportNotificationService reportNotificationService() {
        return reportNotificationService;
    }

    private static Connection buildDatabaseConnection(
            final AppProperties properties) {

        final DatabaseConfig config =
                new DatabaseConfig(
                        properties.getEnvOrProperty("DB_HOST", DB_HOST),
                        properties.getIntEnvOrProperty("DB_PORT", DB_PORT),
                        properties.getEnvOrProperty("DB_NAME", DB_NAME),
                        properties.getEnvOrProperty("DB_USERNAME", DB_USER),
                        properties.getEnvOrProperty("DB_PASSWORD", DB_PASSWORD));

        return DatabaseConnectionFactory.createConnection(config);
    }

    private static SmtpConfig buildSmtpConfig(final AppProperties properties) {
        return new SmtpConfig(
                properties.getEnvOrProperty("SMTP_HOST", SMTP_HOST),
                properties.getIntEnvOrProperty("SMTP_PORT", SMTP_PORT),
                properties.getEnvOrProperty("SMTP_USERNAME", SMTP_USER),
                properties.getEnvOrProperty("SMTP_PASSWORD", SMTP_PASSWORD),
                properties.getEnvOrProperty("SMTP_FROM_ADDRESS", SMTP_FROM),
                properties.getEnvOrProperty("SMTP_FROM_NAME", SMTP_FROM_NAME)
        );
    }
}