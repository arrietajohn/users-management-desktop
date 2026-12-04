
package com.jcaa.usersmanagement.application.port.out;

import com.jcaa.usersmanagement.domain.model.QueryResult;

public interface MilitaryQueryRepositoryPort {

    QueryResult listBattalions();

    QueryResult findSoldier(String soldierId);

    QueryResult findAirForceSoldiers(String unitCode);

    QueryResult listLastMonthTraining();

    QueryResult infantryStatistics();
}
