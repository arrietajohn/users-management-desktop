
package com.jcaa.usersmanagement.application.port.in;

import com.jcaa.usersmanagement.domain.model.QueryResult;

public interface MilitaryQueryUseCase {

    QueryResult listBattalions();

    QueryResult findSoldier(String soldierId);

    QueryResult findAirForceSoldiers(String unitCode);

    QueryResult listLastMonthTraining();

    QueryResult infantryStatistics();
}
