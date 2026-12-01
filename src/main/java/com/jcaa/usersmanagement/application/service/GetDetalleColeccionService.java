package com.jcaa.usersmanagement.application.service;

import com.jcaa.usersmanagement.application.port.in.GetDetalleColeccionUseCase;
import com.jcaa.usersmanagement.application.port.in.GetDetalleColeccionUseCase.ColeccionDetalleResult;
import com.jcaa.usersmanagement.application.port.out.GetDetalleColeccionPort;

import lombok.RequiredArgsConstructor;

import java.util.List;

@RequiredArgsConstructor
public final class GetDetalleColeccionService implements GetDetalleColeccionUseCase {

    private final GetDetalleColeccionPort getDetalleColeccionPort;

    @Override
    public List<ColeccionDetalleResult> execute(final Integer numeroColeccion) {
        return getDetalleColeccionPort.getDetalleColeccion(numeroColeccion);
    }
}