package com.jcaa.usersmanagement.application.port.in;

import java.util.List;

public interface GetObrasByGeneroUseCase {

    List<ObraGeneroResult> execute(String nombreGenero);

    record ObraGeneroResult(
            Integer idGenero,
            String genero,
            String claveObra,
            String obra
    ) {
    }
}

