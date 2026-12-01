package com.jcaa.usersmanagement.application.port.out;

import java.util.List;

import com.jcaa.usersmanagement.application.port.in.GetTotalExistenciasUseCase.ExistenciasResult;

public interface GetTotalExistenciasPort {

    List<ExistenciasResult> getTotalExistencias();
}