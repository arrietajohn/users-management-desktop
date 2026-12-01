package com.jcaa.usersmanagement.application.port.out;

import java.util.List;

import com.jcaa.usersmanagement.application.port.in.GetObrasByAnioUseCase.ObraAnioResult;

public interface GetObrasByAnioPort {

    List<ObraAnioResult> getObrasByAnio(Integer anio);
}