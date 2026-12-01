package com.jcaa.usersmanagement.application.port.in;

import java.util.List;

public interface GetTotalExistenciasUseCase {

    List<ExistenciasResult> execute();

    record ExistenciasResult(
            String tipoProducto,
            Long cantidadTotal
    ) {
    }
}