package com.jcaa.usersmanagement.application.port.out;

import com.jcaa.usersmanagement.application.port.in.GetObrasByArtistaUseCase.ObraArtistaResult;
import java.util.List;

public interface GetObrasByArtistaPort {

    List<ObraArtistaResult> getObrasByArtista(String nombreArtista);
}

