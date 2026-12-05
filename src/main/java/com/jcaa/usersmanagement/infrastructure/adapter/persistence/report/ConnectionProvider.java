package com.jcaa.usersmanagement.infrastructure.adapter.persistence.report;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Abre una conexion nueva cada vez que se ejecuta una consulta. Asi, si la base remota se cae, solo
 * falla esa consulta y la aplicacion puede volver al menu.
 */
@FunctionalInterface
public interface ConnectionProvider {
  Connection open() throws SQLException;
}
