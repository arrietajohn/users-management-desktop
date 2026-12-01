package com.jcaa.usersmanagement.application.port.in;

import java.math.BigDecimal;
import java.util.List;

public interface GetDetalleColeccionUseCase {

    List<ColeccionDetalleResult> execute(Integer numeroColeccion);

    record ColeccionDetalleResult(
            Integer numeroColeccion,
            String promotor,
            Integer numeroCd,
            String obra,
            BigDecimal precioCd,
            BigDecimal precioTotalColeccion
    ) {
    }
}
