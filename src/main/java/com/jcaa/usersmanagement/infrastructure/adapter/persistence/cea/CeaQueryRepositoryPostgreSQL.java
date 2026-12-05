
package com.jcaa.usersmanagement.infrastructure.adapter.persistence.cea;

import com.jcaa.usersmanagement.application.port.out.CeaQueryPort;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class CeaQueryRepositoryPostgreSQL implements CeaQueryPort {

    private final CeaConnectionProvider connectionProvider;

    public CeaQueryRepositoryPostgreSQL(
            CeaConnectionProvider connectionProvider) {
        this.connectionProvider = connectionProvider;
    }

    @Override
    public List<Map<String, Object>> findPersonsBySexAndAgeRange(
            String sex, int minimumAge, int maximumAge) throws SQLException {

        String sql = """
                SELECT id_persona, nombres, apellidos, sexo, edad
                FROM persona
                WHERE sexo = ?
                  AND edad BETWEEN ? AND ?
                ORDER BY apellidos, nombres
                """;

        return executeQuery(sql, statement -> {
            statement.setString(1, sex);
            statement.setInt(2, minimumAge);
            statement.setInt(3, maximumAge);
        });
    }

    @Override
    public List<Map<String, Object>> findPersonsWithBirthplace()
            throws SQLException {

        String sql = """
                SELECT
                    p.id_persona,
                    p.nombres,
                    p.apellidos,
                    m.nombre AS municipio,
                    pr.nombre AS provincia
                FROM persona p
                INNER JOIN municipio m
                    ON p.id_municipio_nacimiento = m.id_municipio
                INNER JOIN provincia pr
                    ON m.id_provincia = pr.id_provincia
                ORDER BY p.apellidos, p.nombres
                """;

        return executeQuery(sql, statement -> {
        });
    }

    @Override
    public List<Map<String, Object>> countPersonsByMunicipality()
            throws SQLException {

        String sql = """
                SELECT
                    m.id_municipio,
                    m.nombre AS municipio,
                    COUNT(DISTINCT pd.id_persona) AS total_personas
                FROM poblacion_derecho pd
                INNER JOIN municipio m
                    ON pd.id_municipio = m.id_municipio
                GROUP BY m.id_municipio, m.nombre
                ORDER BY total_personas DESC, m.nombre
                """;

        return executeQuery(sql, statement -> {
        });
    }

    @Override
    public List<Map<String, Object>> findFamilyRelationships()
            throws SQLException {

        String sql = """
                SELECT
                    rf.id_relacion,
                    po.nombres AS nombres_origen,
                    po.apellidos AS apellidos_origen,
                    pd.nombres AS nombres_destino,
                    pd.apellidos AS apellidos_destino,
                    rf.tipo_parentesco
                FROM relacion_familiar rf
                INNER JOIN persona po
                    ON rf.id_persona_origen = po.id_persona
                INNER JOIN persona pd
                    ON rf.id_persona_destino = pd.id_persona
                ORDER BY rf.id_relacion
                """;

        return executeQuery(sql, statement -> {
        });
    }

    @Override
    public List<Map<String, Object>> findAddressHistoryByPersonId(
            int personId) throws SQLException {

        String sql = """
                SELECT
                    hd.id_cambio,
                    p.id_persona,
                    p.nombres,
                    p.apellidos,
                    da.calle AS calle_anterior,
                    da.numero AS numero_anterior,
                    dn.calle AS calle_nueva,
                    dn.numero AS numero_nuevo,
                    hd.fecha_inicio,
                    hd.fecha_fin,
                    hd.fecha_cambio,
                    hd.pais_destino
                FROM historial_direccion hd
                INNER JOIN persona p
                    ON hd.id_persona = p.id_persona
                LEFT JOIN direccion da
                    ON hd.id_direccion_anterior = da.id_direccion
                INNER JOIN direccion dn
                    ON hd.id_direccion_nueva = dn.id_direccion
                WHERE hd.id_persona = ?
                ORDER BY hd.fecha_cambio DESC
                """;

        return executeQuery(sql, statement ->
                statement.setInt(1, personId));
    }

    private List<Map<String, Object>> executeQuery(
            String sql, SqlParameterSetter parameterSetter)
            throws SQLException {

        List<Map<String, Object>> results = new ArrayList<>();

        try (Connection connection = connectionProvider.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            parameterSetter.setParameters(statement);

            try (ResultSet resultSet = statement.executeQuery()) {
                ResultSetMetaData metadata = resultSet.getMetaData();
                int columnCount = metadata.getColumnCount();

                while (resultSet.next()) {
                    Map<String, Object> row = new LinkedHashMap<>();

                    for (int i = 1; i <= columnCount; i++) {
                        row.put(
                                metadata.getColumnLabel(i),
                                resultSet.getObject(i)
                        );
                    }

                    results.add(row);
                }
            }
        }

        return results;
    }

    @FunctionalInterface
    private interface SqlParameterSetter {
        void setParameters(PreparedStatement statement)
                throws SQLException;
    }
}
