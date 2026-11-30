package com.jcaa.usersmanagement.application.service;

import com.jcaa.usersmanagement.application.port.in.GetObrasByGeneroUseCase;
import com.jcaa.usersmanagement.application.port.in.GetObrasByGeneroUseCase.ObraGeneroResult;
import com.jcaa.usersmanagement.application.port.out.GetObrasByGeneroPort;

import lombok.RequiredArgsConstructor;

import java.util.List;

@RequiredArgsConstructor
public final class GetObrasByGeneroService implements GetObrasByGeneroUseCase {

    private final GetObrasByGeneroPort getObrasByGeneroPort;

    @Override
    public List<ObraGeneroResult> execute(final String nombreGenero) {
        return getObrasByGeneroPort.getObrasByGenero(nombreGenero);
    }
}