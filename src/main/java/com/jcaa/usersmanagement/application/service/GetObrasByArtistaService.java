package com.jcaa.usersmanagement.application.service;

import com.jcaa.usersmanagement.application.port.in.GetObrasByArtistaUseCase;
import com.jcaa.usersmanagement.application.port.in.GetObrasByArtistaUseCase.ObraArtistaResult;
import com.jcaa.usersmanagement.application.port.out.GetObrasByArtistaPort;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RequiredArgsConstructor
public final class GetObrasByArtistaService implements GetObrasByArtistaUseCase {

    private final GetObrasByArtistaPort getObrasByArtistaPort;

    @Override
    public List<ObraArtistaResult> execute(final String nombreArtista) {
        return getObrasByArtistaPort.getObrasByArtista(nombreArtista);
    }
}

