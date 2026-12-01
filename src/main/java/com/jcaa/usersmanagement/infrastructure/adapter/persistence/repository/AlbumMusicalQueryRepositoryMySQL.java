package com.jcaa.usersmanagement.infrastructure.adapter.persistence.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.jcaa.usersmanagement.application.port.in.GetDetalleColeccionUseCase.ColeccionDetalleResult;
import com.jcaa.usersmanagement.application.port.in.GetObrasByAnioUseCase.ObraAnioResult;
import com.jcaa.usersmanagement.application.port.in.GetObrasByArtistaUseCase.ObraArtistaResult;
import com.jcaa.usersmanagement.application.port.in.GetObrasByGeneroUseCase.ObraGeneroResult;
import com.jcaa.usersmanagement.application.port.in.GetTotalExistenciasUseCase.ExistenciasResult;
import com.jcaa.usersmanagement.application.port.out.GetDetalleColeccionPort;
import com.jcaa.usersmanagement.application.port.out.GetObrasByAnioPort;
import com.jcaa.usersmanagement.application.port.out.GetObrasByArtistaPort;
import com.jcaa.usersmanagement.application.port.out.GetObrasByGeneroPort;
import com.jcaa.usersmanagement.application.port.out.GetTotalExistenciasPort;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.exception.PersistenceException;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class AlbumMusicalQueryRepositoryMySQL
        implements GetObrasByArtistaPort,
                   GetObrasByGeneroPort,
                   GetObrasByAnioPort,
                   GetDetalleColeccionPort,
                   GetTotalExistenciasPort {

    // Consulta 1: buscar obras por artista
    private static final String SQL_OBRAS_BY_ARTISTA =
            "SELECT a.id_artista, a.nombre AS artista, "
            + "o.clave_obra, o.nombre AS obra "
            + "FROM artistas a "
            + "INNER JOIN participa_en p ON a.id_artista = p.id_artista "
            + "INNER JOIN obra o ON p.clave_obra = o.clave_obra "
            + "WHERE a.nombre = ? "
            + "ORDER BY o.nombre";

    // Consulta 2: buscar obras por género musical
    private static final String SQL_OBRAS_BY_GENERO =
            "SELECT g.id_genero, g.nombre AS genero, "
            + "o.clave_obra, o.nombre AS obra "
            + "FROM generos g "
            + "INNER JOIN obra_genero og ON g.id_genero = og.id_genero "
            + "INNER JOIN obra o ON og.clave_obra = o.clave_obra "
            + "WHERE g.nombre = ? "
            + "ORDER BY o.nombre";

    // Consulta 3: buscar obras por año de edición
    private static final String SQL_OBRAS_BY_ANIO =
            "SELECT e.id_edicion, e.fecha_edicion, "
            + "o.clave_obra, o.nombre AS obra, "
            + "e.nombre_compania AS compania_discografica "
            + "FROM ediciones e "
            + "INNER JOIN obra o ON e.clave_obra = o.clave_obra "
            + "WHERE YEAR(e.fecha_edicion) = ? "
            + "ORDER BY o.nombre";

    // Consulta 4: consultar detalles y precio total de una colección
    private static final String SQL_DETALLE_COLECCION =
            "SELECT c.numero_coleccion, c.promotor, "
            + "cd.numero_cd, o.nombre AS obra, "
            + "cd.pvp AS precio_cd, "
            + "SUM(cd.pvp) OVER (PARTITION BY c.numero_coleccion) "
            + "AS precio_total_coleccion "
            + "FROM colecciones c "
            + "INNER JOIN compuesta_por cp "
            + "ON c.numero_coleccion = cp.clave_coleccion "
            + "INNER JOIN cds cd ON cp.clave_cd = cd.numero_cd "
            + "INNER JOIN obra o ON cd.clave_obra = o.clave_obra "
            + "WHERE c.numero_coleccion = ? "
            + "ORDER BY cd.numero_cd";

    // Consulta 5: consultar cantidad total de CD y colecciones
    private static final String SQL_TOTAL_EXISTENCIAS =
            "SELECT 'CD' AS tipo_producto, "
            + "SUM(existencias) AS cantidad_total "
            + "FROM cds "
            + "UNION ALL "
            + "SELECT 'Colecciones', SUM(existencias) "
            + "FROM colecciones";

    private final Connection connection;

    // Ejecutar consulta 1
    @Override
    public List<ObraArtistaResult> getObrasByArtista(
            final String nombreArtista) {

        final List<ObraArtistaResult> resultados = new ArrayList<>();

        try (final PreparedStatement statement =
                     connection.prepareStatement(SQL_OBRAS_BY_ARTISTA)) {

            statement.setString(1, nombreArtista);

            try (final ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    final ObraArtistaResult resultado =
                            new ObraArtistaResult(
                                    resultSet.getInt("id_artista"),
                                    resultSet.getString("artista"),
                                    resultSet.getString("clave_obra"),
                                    resultSet.getString("obra")
                            );

                    resultados.add(resultado);
                }
            }

            return resultados;

        } catch (final SQLException exception) {
            throw PersistenceException.becauseFindAllFailed(exception);
        }
    }

    // Ejecutar consulta 2
    @Override
    public List<ObraGeneroResult> getObrasByGenero(
            final String nombreGenero) {

        final List<ObraGeneroResult> resultados = new ArrayList<>();

        try (final PreparedStatement statement =
                     connection.prepareStatement(SQL_OBRAS_BY_GENERO)) {

            statement.setString(1, nombreGenero);

            try (final ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    final ObraGeneroResult resultado =
                            new ObraGeneroResult(
                                    resultSet.getInt("id_genero"),
                                    resultSet.getString("genero"),
                                    resultSet.getString("clave_obra"),
                                    resultSet.getString("obra")
                            );

                    resultados.add(resultado);
                }
            }

            return resultados;

        } catch (final SQLException exception) {
            throw PersistenceException.becauseFindAllFailed(exception);
        }
    }

    // Ejecutar consulta 3
    @Override
    public List<ObraAnioResult> getObrasByAnio(final Integer anio) {

        final List<ObraAnioResult> resultados = new ArrayList<>();

        try (final PreparedStatement statement =
                     connection.prepareStatement(SQL_OBRAS_BY_ANIO)) {

            statement.setInt(1, anio);

            try (final ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    final ObraAnioResult resultado =
                            new ObraAnioResult(
                                    resultSet.getInt("id_edicion"),
                                    resultSet.getDate("fecha_edicion").toLocalDate(),
                                    resultSet.getString("clave_obra"),
                                    resultSet.getString("obra"),
                                    resultSet.getString("compania_discografica")
                            );

                    resultados.add(resultado);
                }
            }

            return resultados;

        } catch (final SQLException exception) {
            throw PersistenceException.becauseFindAllFailed(exception);
        }
    }

    // Ejecutar consulta 4
    @Override
    public List<ColeccionDetalleResult> getDetalleColeccion(
            final Integer numeroColeccion) {

        final List<ColeccionDetalleResult> resultados = new ArrayList<>();

        try (final PreparedStatement statement =
                     connection.prepareStatement(SQL_DETALLE_COLECCION)) {

            statement.setInt(1, numeroColeccion);

            try (final ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    final ColeccionDetalleResult resultado =
                            new ColeccionDetalleResult(
                                    resultSet.getInt("numero_coleccion"),
                                    resultSet.getString("promotor"),
                                    resultSet.getInt("numero_cd"),
                                    resultSet.getString("obra"),
                                    resultSet.getBigDecimal("precio_cd"),
                                    resultSet.getBigDecimal("precio_total_coleccion")
                            );

                    resultados.add(resultado);
                }
            }

            return resultados;

        } catch (final SQLException exception) {
            throw PersistenceException.becauseFindAllFailed(exception);
        }
    }

    // Ejecutar consulta 5
    @Override
    public List<ExistenciasResult> getTotalExistencias() {

        final List<ExistenciasResult> resultados = new ArrayList<>();

        try (final PreparedStatement statement =
                     connection.prepareStatement(SQL_TOTAL_EXISTENCIAS)) {

            try (final ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    final ExistenciasResult resultado =
                            new ExistenciasResult(
                                    resultSet.getString("tipo_producto"),
                                    resultSet.getLong("cantidad_total")
                            );

                    resultados.add(resultado);
                }
            }

            return resultados;

        } catch (final SQLException exception) {
            throw PersistenceException.becauseFindAllFailed(exception);
        }
    }
}
