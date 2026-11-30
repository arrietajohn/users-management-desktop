package com.jcaa.usersmanagement.infrastructure.adapter.persistence.repository;

import com.jcaa.usersmanagement.application.port.in.GetObrasByArtistaUseCase.ObraArtistaResult;
import com.jcaa.usersmanagement.application.port.out.GetObrasByArtistaPort;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.exception.PersistenceException;
import lombok.RequiredArgsConstructor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor
public final class AlbumMusicalQueryRepositoryMySQL
        implements GetObrasByArtistaPort {

    private static final String SQL_OBRAS_BY_ARTISTA =
            "SELECT a.id_artista, a.nombre AS artista, "
            + "o.clave_obra, o.nombre AS obra "
            + "FROM artistas a "
            + "INNER JOIN participa_en p ON a.id_artista = p.id_artista "
            + "INNER JOIN obra o ON p.clave_obra = o.clave_obra "
            + "WHERE a.nombre = ? "
            + "ORDER BY o.nombre";

    private final Connection connection;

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
}
