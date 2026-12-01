package com.jcaa.usersmanagement.application.port.in;

import java.time.LocalDate;
import java.util.List;

public interface GetObrasByAnioUseCase {

    List<ObraAnioResult> execute(Integer anio);

    record ObraAnioResult(
            Integer idEdicion,
            LocalDate fechaEdicion,
            String claveObra,
            String obra,
            String companiaDiscografica
    ) {
    }
}