package com.jcaa.usersmanagement.infrastructure.config;

import com.jcaa.usersmanagement.application.port.in.CreateTeacherUseCase;
import com.jcaa.usersmanagement.application.port.in.CreateTfcUseCase;
import com.jcaa.usersmanagement.application.port.in.CreateUserUseCase;
import com.jcaa.usersmanagement.application.port.in.DeleteTeacherUseCase;
import com.jcaa.usersmanagement.application.port.in.DeleteTfcUseCase;
import com.jcaa.usersmanagement.application.port.in.DeleteUserUseCase;
import com.jcaa.usersmanagement.application.port.in.GetAllTeachersUseCase;
import com.jcaa.usersmanagement.application.port.in.GetAllTfcsUseCase;
import com.jcaa.usersmanagement.application.port.in.GetAllUsersUseCase;
import com.jcaa.usersmanagement.application.port.in.GetTeacherByDniUseCase;
import com.jcaa.usersmanagement.application.port.in.GetTeacherByIdUseCase;
import com.jcaa.usersmanagement.application.port.in.GetTfcByIdUseCase;
import com.jcaa.usersmanagement.application.port.in.GetUserByIdUseCase;
import com.jcaa.usersmanagement.application.port.in.LoginUseCase;
import com.jcaa.usersmanagement.application.port.in.UpdateTeacherUseCase;
import com.jcaa.usersmanagement.application.port.in.UpdateTfcUseCase;
import com.jcaa.usersmanagement.application.port.in.UpdateUserUseCase;
import com.jcaa.usersmanagement.application.service.*;
import com.jcaa.usersmanagement.infrastructure.adapter.email.JavaMailEmailSenderAdapter;
import com.jcaa.usersmanagement.infrastructure.adapter.email.SmtpConfig;
import com.jcaa.usersmanagement.infrastructure.adapter.export.ExcelReportExportStrategy;
import com.jcaa.usersmanagement.infrastructure.adapter.export.JsonReportExportStrategy;
import com.jcaa.usersmanagement.infrastructure.adapter.export.PdfReportExportStrategy;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.config.DatabaseConfig;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.config.DatabaseConnectionFactory;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.repository.CeaQueryRepositoryMySQL;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.repository.TeacherRepositoryMySQL;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.repository.TfcRepositoryMySQL;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.repository.UserRepositoryMySQL;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.CeaQueryController;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.TeacherController;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.TfcController;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.UserController;

import jakarta.validation.Validator;
import java.sql.Connection;
import java.util.List;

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
  private final TeacherController teacherController;
  private final TfcController tfcController;
  private final CeaQueryController ceaQueryController;
  private final ReportExportService reportExportService;
  private final ReportNotificationService reportNotificationService; // <-- 1. NUEVO CAMPO

  public DependencyContainer() {
    final AppProperties properties = new AppProperties();

    final Connection connection = buildDatabaseConnection(properties);
    final UserRepositoryMySQL userRepository = new UserRepositoryMySQL(connection);
    final TeacherRepositoryMySQL teacherRepository = new TeacherRepositoryMySQL(connection);
    final TfcRepositoryMySQL tfcRepository = new TfcRepositoryMySQL(connection);

    final JavaMailEmailSenderAdapter emailSender =
            new JavaMailEmailSenderAdapter(buildSmtpConfig(properties));
    final EmailNotificationService emailNotification = new EmailNotificationService(emailSender);

    // Construir Validator para las validaciones en la capa de aplicación
    final Validator validator = ValidatorProvider.buildValidator();

    // --- Módulo de Usuarios ---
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

    // --- Módulo de Profesores ---
    final CreateTeacherUseCase createTeacherUseCase =
            new CreateTeacherService(teacherRepository, teacherRepository, validator);
    final UpdateTeacherUseCase updateTeacherUseCase =
            new UpdateTeacherService(teacherRepository, teacherRepository, teacherRepository, validator);
    final DeleteTeacherUseCase deleteTeacherUseCase =
            new DeleteTeacherService(teacherRepository, teacherRepository, validator);
    final GetTeacherByIdUseCase getTeacherByIdUseCase =
            new GetTeacherByIdService(teacherRepository, validator);
    final GetTeacherByDniUseCase getTeacherByDniUseCase =
            new GetTeacherByDniService(teacherRepository, validator);
    final GetAllTeachersUseCase getAllTeachersUseCase =
            new GetAllTeachersService(teacherRepository);

    this.teacherController =
            new TeacherController(
                    createTeacherUseCase,
                    updateTeacherUseCase,
                    deleteTeacherUseCase,
                    getTeacherByIdUseCase,
                    getTeacherByDniUseCase,
                    getAllTeachersUseCase);

    // --- Módulo de Trabajos de Grado (TFC) ---
    final CreateTfcUseCase createTfcUseCase =
            new CreateTfcService(tfcRepository, tfcRepository, teacherRepository, validator);
    final UpdateTfcUseCase updateTfcUseCase =
            new UpdateTfcService(tfcRepository, tfcRepository, teacherRepository, validator);
    final DeleteTfcUseCase deleteTfcUseCase =
            new DeleteTfcService(tfcRepository, tfcRepository, teacherRepository, validator);
    final GetTfcByIdUseCase getTfcByIdUseCase =
            new GetTfcByIdService(tfcRepository, validator);
    final GetAllTfcsUseCase getAllTfcsUseCase =
            new GetAllTfcsService(tfcRepository);

    this.tfcController =
            new TfcController(
                    createTfcUseCase,
                    updateTfcUseCase,
                    deleteTfcUseCase,
                    getTfcByIdUseCase,
                    getAllTfcsUseCase);

    // --- Módulo de Consultas Analíticas CEA ---
    final CeaQueryRepositoryMySQL ceaQueryRepository = new CeaQueryRepositoryMySQL(connection);
    final CeaQueryService ceaQueryService = new CeaQueryService(ceaQueryRepository);
    this.ceaQueryController = new CeaQueryController(ceaQueryService);

    // --- Módulo de Exportación de Reportes (Patrón Strategy) ---
    this.reportExportService =
            new ReportExportService(
                    List.of(
                            new JsonReportExportStrategy(),
                            new ExcelReportExportStrategy(),
                            new PdfReportExportStrategy()));

    // --- Módulo de Notificación de Reportes por Correo SMTP ---
    this.reportNotificationService = new ReportNotificationService(emailSender); // <-- 2. NUEVA INSTANCIA
  }

  public UserController userController() {
    return userController;
  }

  public TeacherController teacherController() {
    return teacherController;
  }

  public TfcController tfcController() {
    return tfcController;
  }

  public CeaQueryController ceaQueryController() {
    return ceaQueryController;
  }

  public ReportExportService reportExportService() {
    return reportExportService;
  }

  public ReportNotificationService reportNotificationService() { // <-- 3. NUEVO GETTER
    return reportNotificationService;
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