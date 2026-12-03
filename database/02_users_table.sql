-- ==========================================================================
-- Tabla users (casos de uso de Usuario: opciones 1 a 6 del menu)
-- Motor: Microsoft SQL Server
-- Base de datos: 7502523001_3_MODELOS
-- Ejecutar despues de 01_agencia_castings_backup.sql:
--   sqlcmd -S localhost -E -C -i database/02_users_table.sql
-- Es idempotente: si la tabla o el usuario inicial ya existen, no hace nada.
-- ==========================================================================

USE [7502523001_3_MODELOS];
GO

IF OBJECT_ID(N'dbo.users', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.users (
        id         VARCHAR(36)  NOT NULL,
        name       VARCHAR(100) NOT NULL,
        email      VARCHAR(150) NOT NULL,
        password   VARCHAR(255) NOT NULL,
        role       VARCHAR(20)  NOT NULL,
        status     VARCHAR(20)  NOT NULL CONSTRAINT DF_USERS_STATUS DEFAULT 'PENDING',
        created_at DATETIME2    NOT NULL CONSTRAINT DF_USERS_CREATED DEFAULT SYSDATETIME(),
        updated_at DATETIME2    NOT NULL CONSTRAINT DF_USERS_UPDATED DEFAULT SYSDATETIME(),
        CONSTRAINT PK_USERS PRIMARY KEY (id),
        CONSTRAINT UQ_USERS_EMAIL UNIQUE (email),
        CONSTRAINT CK_USERS_ROLE CHECK (role IN ('ADMIN', 'MEMBER', 'REVIEWER')),
        CONSTRAINT CK_USERS_STATUS CHECK (status IN ('ACTIVE', 'INACTIVE', 'PENDING', 'BLOCKED'))
    );
END;
GO

-- Usuario administrador inicial para probar el login (opcion 6).
-- Email: admin@castings.local  |  Contrasena: Admin1234!  (hash BCrypt, costo 12)
-- Cambiela despues de la primera prueba con la opcion 4 (Update user).
IF NOT EXISTS (SELECT 1 FROM dbo.users WHERE email = 'admin@castings.local')
BEGIN
    INSERT INTO dbo.users (id, name, email, password, role, status, created_at, updated_at)
    VALUES ('7f3c2a10-5b1e-4c9d-9a2f-1e8b6d4c3a01',
            'Administrador',
            'admin@castings.local',
            '$2a$12$BapXu.atFxcAFyiTeHn3nOs4/UsNiIJElAmesAWms4kS.nqJEYZY2',
            'ADMIN',
            'ACTIVE',
            SYSDATETIME(),
            SYSDATETIME());
END;
GO
