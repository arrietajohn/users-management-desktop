
package com.jcaa.usersmanagement.application.service;

import com.jcaa.usersmanagement.application.port.in.MilitaryQueryUseCase;
import com.jcaa.usersmanagement.application.port.out.MilitaryQueryRepositoryPort;
import com.jcaa.usersmanagement.domain.model.QueryResult;

public final class MilitaryQueryService
        implements MilitaryQueryUseCase {

    private final MilitaryQueryRepositoryPort repository;

    public MilitaryQueryService(
            MilitaryQueryRepositoryPort repository) {
        this.repository = repository;
    }

    @Override
    public QueryResult listBattalions() {
        return repository.listBattalions();
    }

    @Override
    public QueryResult findSoldier(String soldierId) {

        if (soldierId == null || soldierId.isBlank()) {
            throw new IllegalArgumentException(
                    "Debe ingresar el ID del soldado.");
        }

        return repository.findSoldier(soldierId.trim());
    }

    @Override
    public QueryResult findAirForceSoldiers(String unitCode) {

        if (unitCode == null || unitCode.isBlank()) {
            throw new IllegalArgumentException(
                    "Debe ingresar el codigo de la unidad.");
        }

        return repository.findAirForceSoldiers(unitCode.trim());
    }

    @Override
    public QueryResult listLastMonthTraining() {
        return repository.listLastMonthTraining();
    }

    @Override
    public QueryResult infantryStatistics() {
        return repository.infantryStatistics();
    }
}
