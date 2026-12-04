
package com.jcaa.usersmanagement.infrastructure.adapter.persistence.repository;

import com.jcaa.usersmanagement.application.port.out.MilitaryQueryRepositoryPort;
import com.jcaa.usersmanagement.domain.model.QueryResult;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public final class MilitaryQueryRepositoryMySQL
        implements MilitaryQueryRepositoryPort {

    private final Connection connection;

    public MilitaryQueryRepositoryMySQL(Connection connection) {
        this.connection = connection;
    }

    // CONSULTA CEA N. 1
    @Override
    public QueryResult listBattalions() {

        String sql = """
                SELECT name AS nombre,
                       code AS codigo,
                       creation_date AS fecha_creacion
                FROM military_units
                WHERE unit_type = 'BATALLON'
                ORDER BY code
                """;

        return execute("Listado de batallones", sql);
    }

    // CONSULTA CEA N. 2
    @Override
    public QueryResult findSoldier(String soldierId) {

        String sql = """
                SELECT
                    s.code AS codigo_militar,
                    CONCAT_WS(' ', s.first_name, s.second_name,
                        s.first_surname, s.second_surname) AS soldado,
                    s.identity_document AS documento,
                    s.military_rank AS rango,
                    c.name AS cuerpo_militar,
                    u.name AS unidad,
                    u.unit_type AS componente,
                    r.name AS labor
                FROM soldiers s
                LEFT JOIN soldier_assignments a
                    ON s.id = a.soldier_id
                LEFT JOIN military_units u
                    ON a.unit_id = u.id
                LEFT JOIN military_corps c
                    ON u.corps_id = c.id
                LEFT JOIN military_roles r
                    ON a.role_id = r.id
                WHERE s.id = ?
                """;

        return execute(
                "Informacion del soldado",
                sql,
                soldierId
        );
    }

    // CONSULTA CEA N. 4
    @Override
    public QueryResult findAirForceSoldiers(String unitCode) {

        String sql = """
                SELECT
                    s.code AS codigo,
                    CONCAT_WS(' ', s.first_name, s.second_name,
                        s.first_surname, s.second_surname) AS soldado,
                    s.identity_document AS documento,
                    s.military_rank AS rango,
                    s.birth_date AS fecha_nacimiento,
                    u.name AS unidad,
                    r.name AS labor
                FROM soldiers s
                JOIN soldier_assignments a
                    ON s.id = a.soldier_id
                JOIN military_units u
                    ON a.unit_id = u.id
                JOIN military_corps c
                    ON u.corps_id = c.id
                JOIN military_roles r
                    ON a.role_id = r.id
                WHERE c.code = 'FAC'
                    AND u.code = ?
                    AND a.status = 'ACTIVE'
                    AND a.assigned_date <= CURDATE()
                    AND (a.end_date IS NULL
                         OR a.end_date >= CURDATE())
                ORDER BY s.first_surname
                """;

        return execute(
                "Soldados de la Fuerza Aerea",
                sql,
                unitCode
        );
    }

    // CONSULTA CEA N. 5
    @Override
    public QueryResult listLastMonthTraining() {

        String sql = """
                SELECT
                    t.code AS codigo,
                    t.name AS entrenamiento,
                    t.activity_date AS fecha,
                    u.name AS unidad,
                    CONCAT_WS(' ', s.first_name, s.second_name,
                        s.first_surname, s.second_surname)
                        AS responsable
                FROM training_activities t
                JOIN soldiers s
                    ON t.leader_id = s.id
                JOIN military_units u
                    ON t.unit_id = u.id
                WHERE t.activity_date >= DATE_FORMAT(
                    CURDATE() - INTERVAL 1 MONTH, '%Y-%m-01')
                AND t.activity_date < DATE_FORMAT(
                    CURDATE(), '%Y-%m-01')
                ORDER BY t.activity_date
                """;

        return execute(
                "Entrenamientos del ultimo mes",
                sql
        );
    }

    // CONSULTA CEA N. 10
    @Override
    public QueryResult infantryStatistics() {

        String sql = """
                WITH RECURSIVE division_units AS (
                    SELECT id
                    FROM military_units
                    WHERE code = 'DIV01'

                    UNION ALL

                    SELECT u.id
                    FROM military_units u
                    JOIN division_units d
                        ON u.parent_unit_id = d.id
                )
                SELECT
                    COUNT(DISTINCT a.soldier_id)
                        AS total_soldados,
                    COUNT(DISTINCT CASE
                        WHEN a.status = 'ACTIVE'
                        AND a.assigned_date <= CURDATE()
                        AND (a.end_date IS NULL
                             OR a.end_date >= CURDATE())
                        THEN a.soldier_id
                    END) AS soldados_activos
                FROM soldier_assignments a
                JOIN division_units d
                    ON a.unit_id = d.id
                """;

        return execute(
                "Estadisticas de Infanteria",
                sql
        );
    }

    // METODO GENERAL PARA EJECUTAR CONSULTAS
    private QueryResult execute(
            String queryName,
            String sql,
            Object... parameters) {

        List<String> columns = new ArrayList<>();
        List<List<Object>> rows = new ArrayList<>();

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            for (int i = 0; i < parameters.length; i++) {
                statement.setObject(i + 1, parameters[i]);
            }

            try (ResultSet result = statement.executeQuery()) {

                ResultSetMetaData metadata =
                        result.getMetaData();

                int columnCount = metadata.getColumnCount();

                for (int i = 1; i <= columnCount; i++) {
                    columns.add(metadata.getColumnLabel(i));
                }

                while (result.next()) {

                    List<Object> row = new ArrayList<>();

                    for (int i = 1; i <= columnCount; i++) {

                        Object value = result.getObject(i);

                        if (value instanceof java.sql.Date date) {
                            value = date.toLocalDate().toString();
                        }

                        row.add(value == null ? "" : value);
                    }

                    rows.add(row);
                }
            }

            return new QueryResult(queryName, columns, rows);

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "No se pudo ejecutar la consulta. "
                    + "Verifique la conexion y la base de datos.",
                    e
            );
        }
    }
}
