package com.jcaa.usersmanagement.application.service;

import java.util.List;

import com.jcaa.usersmanagement.application.port.in.GetTotalExistenciasUseCase;
import com.jcaa.usersmanagement.application.port.out.GetTotalExistenciasPort;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class GetTotalExistenciasService implements GetTotalExistenciasUseCase {

    private final GetTotalExistenciasPort getTotalExistenciasPort;

    @Override
    public List<ExistenciasResult> execute() {
        return getTotalExistenciasPort.getTotalExistencias();
    }
}