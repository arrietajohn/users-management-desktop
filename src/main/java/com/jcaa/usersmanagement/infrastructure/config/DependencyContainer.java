
package com.jcaa.usersmanagement.infrastructure.config;

import com.jcaa.usersmanagement.application.port.in.CreateUserUseCase;
import com.jcaa.usersmanagement.application.port.in.DeleteUserUseCase;
import com.jcaa.usersmanagement.application.port.in.GetAllUsersUseCase;
import com.jcaa.usersmanagement.application.port.in.GetUserByIdUseCase;
import com.jcaa.usersmanagement.application.port.in.LoginUseCase;
import com.jcaa.usersmanagement.application.port.in.ManageSoldierUseCase;
import java.util.List;
import com.jcaa.usersmanagement.application.port.in.UpdateUserUseCase;
import com.jcaa.usersmanagement.application.port.in.MilitaryQueryUseCase;
import com.jcaa.usersmanagement.application.service.MilitaryQueryService;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.repository.MilitaryQueryRepositoryMySQL;

import com.jcaa.usersmanagement.application.service.CreateUserService;
import com.jcaa.usersmanagement.application.service.ReportNotificationService;
import com.jcaa.usersmanagement.application.service.DeleteUserService;
import com.jcaa.usersmanagement.application.service.EmailNotificationService;
import com.jcaa.usersmanagement.application.service.GetAllUsersService;
import com.jcaa.usersmanagement.application.service.GetUserByIdService;
import com.jcaa.usersmanagement.application.service.LoginService;
import com.jcaa.usersmanagement.application.service.ReportExportService;
import com.jcaa.usersmanagement.application.service.ReportNotificationService;
import com.jcaa.usersmanagement.application.service.ManageSoldierService;
import com.jcaa.usersmanagement.application.service.UpdateUserService;

import com.jcaa.usersmanagement.infrastructure.adapter.email.JavaMailEmailSenderAdapter;
import com.jcaa.usersmanagement.infrastructure.adapter.email.SmtpConfig;
import com.jcaa.usersmanagement.infrastructure.adapter.export.JsonExporter;
import com.jcaa.usersmanagement.infrastructure.adapter.export.ExcelExporter;
import com.jcaa.usersmanagement.infrastructure.adapter.export.PdfExporter;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.config.DatabaseConfig;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.config.DatabaseConnectionFactory;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.repository.SoldierRepositoryMySQL;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.repository.UserRepositoryMySQL;

import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.SoldierController;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.UserController;

import jakarta.validation.Validator;
import java.sql.Connection;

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
        private final SoldierController soldierController;
        private final MilitaryQueryUseCase militaryQueryUseCase;
        private final ReportExportService reportExportService;
        private final ReportNotificationService reportNotificationService;

        public DependencyContainer() {

                final AppProperties properties = new AppProperties();

                // ==========================================
                // CONFIGURACION DE USUARIOS
                // ==========================================

                final Connection connection = buildDatabaseConnection(properties);

                final UserRepositoryMySQL userRepository = new UserRepositoryMySQL(connection);

                final JavaMailEmailSenderAdapter emailSender = new JavaMailEmailSenderAdapter(
                                buildSmtpConfig(properties));

                final EmailNotificationService emailNotification = new EmailNotificationService(emailSender);

                final Validator validator = ValidatorProvider.buildValidator();

                final CreateUserUseCase createUserUseCase = new CreateUserService(
                                userRepository,
                                userRepository,
                                emailNotification,
                                validator);

                final UpdateUserUseCase updateUserUseCase = new UpdateUserService(
                                userRepository,
                                userRepository,
                                userRepository,
                                emailNotification,
                                validator);

                final DeleteUserUseCase deleteUserUseCase = new DeleteUserService(
                                userRepository,
                                userRepository,
                                validator);

                final GetUserByIdUseCase getUserByIdUseCase = new GetUserByIdService(
                                userRepository,
                                validator);

                final GetAllUsersUseCase getAllUsersUseCase = new GetAllUsersService(userRepository);

                final LoginUseCase loginUseCase = new LoginService(userRepository, validator);

                this.userController = new UserController(
                                createUserUseCase,
                                updateUserUseCase,
                                deleteUserUseCase,
                                getUserByIdUseCase,
                                getAllUsersUseCase,
                                loginUseCase);

                // ==========================================
                // CONFIGURACION DE SOLDADOS
                // ==========================================

                final SoldierRepositoryMySQL soldierRepository = new SoldierRepositoryMySQL(connection);

                final ManageSoldierUseCase soldierUseCase = new ManageSoldierService(soldierRepository);

                this.soldierController = new SoldierController(soldierUseCase);
                // CONFIGURACION DE CONSULTAS DEL CEA

                // CONFIGURACION DE CONSULTAS DEL CEA

                final MilitaryQueryRepositoryMySQL militaryRepository = new MilitaryQueryRepositoryMySQL(connection);

                this.militaryQueryUseCase = new MilitaryQueryService(militaryRepository);

                // CONFIGURACION DE EXPORTADORES

                this.reportExportService = new ReportExportService(
                                List.of(
                                                new JsonExporter(),
                                                new ExcelExporter(),
                                                new PdfExporter()));

                // CONFIGURACION DE NOTIFICACIONES (PASO 4.3)

                this.reportNotificationService = new ReportNotificationService(emailSender);

        }

        // ==========================================
        // CONTROLADORES
        // ==========================================

        public UserController userController() {
                return userController;
        }

        public SoldierController soldierController() {
                return soldierController;
        }

        public MilitaryQueryUseCase militaryQueryUseCase() {
                return militaryQueryUseCase;
        }

        public ReportExportService reportExportService() {
                return reportExportService;
        }

        public ReportNotificationService reportNotificationService() {
                return reportNotificationService;
        }

        // ==========================================
        // CONFIGURACION DE BASE DE DATOS
        // ==========================================

        private static Connection buildDatabaseConnection(
                        final AppProperties properties) {

                final DatabaseConfig config = new DatabaseConfig(
                                properties.get(DB_HOST),
                                properties.getInt(DB_PORT),
                                properties.get(DB_NAME),
                                properties.get(DB_USER),
                                properties.get(DB_PASSWORD));

                return DatabaseConnectionFactory.createConnection(config);
        }

        // ==========================================
        // CONFIGURACION DE CORREO
        // ==========================================

        private static SmtpConfig buildSmtpConfig(
                        final AppProperties properties) {

                return new SmtpConfig(
                                properties.get(SMTP_HOST),
                                properties.getInt(SMTP_PORT),
                                properties.get(SMTP_USER),
                                properties.get(SMTP_PASSWORD),
                                properties.get(SMTP_FROM),
                                properties.get(SMTP_FROM_NAME));
        }
}
