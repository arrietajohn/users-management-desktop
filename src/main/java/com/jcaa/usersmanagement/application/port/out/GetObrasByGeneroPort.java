package com.jcaa.usersmanagement.application.port.out;

import com.jcaa.usersmanagement.application.port.in.GetObrasByGeneroUseCase.ObraGeneroResult;

import java.util.List;

public interface GetObrasByGeneroPort {

    List<ObraGeneroResult> getObrasByGenero(String nombreGenero);
}