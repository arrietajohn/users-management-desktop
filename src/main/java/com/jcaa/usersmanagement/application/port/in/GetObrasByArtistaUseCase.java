package com.jcaa.usersmanagement.application.port.in;

import java.util.List;

public interface GetObrasByArtistaUseCase {

    List<ObraArtistaResult> execute(String nombreArtista);

    record ObraArtistaResult(
            Integer idArtista,
            String artista,
            String claveObra,
            String obra
    ) {
    }
}
