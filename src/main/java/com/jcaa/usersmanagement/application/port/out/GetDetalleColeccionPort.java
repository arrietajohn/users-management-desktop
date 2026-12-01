package com.jcaa.usersmanagement.application.port.out;

import com.jcaa.usersmanagement.application.port.in.GetDetalleColeccionUseCase.ColeccionDetalleResult;

import java.util.List;

public interface GetDetalleColeccionPort {

    List<ColeccionDetalleResult> getDetalleColeccion(Integer numeroColeccion);
}
