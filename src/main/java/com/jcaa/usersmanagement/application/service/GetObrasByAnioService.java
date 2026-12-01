package com.jcaa.usersmanagement.application.service;

import java.util.List;

import com.jcaa.usersmanagement.application.port.in.GetObrasByAnioUseCase;
import com.jcaa.usersmanagement.application.port.out.GetObrasByAnioPort;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class GetObrasByAnioService implements GetObrasByAnioUseCase {

    private final GetObrasByAnioPort getObrasByAnioPort;

    @Override
    public List<ObraAnioResult> execute(final Integer anio) {
        return getObrasByAnioPort.getObrasByAnio(anio);
    }
}