package com.jcaa.usersmanagement.application.port.out;

import com.jcaa.usersmanagement.domain.model.QueryReport;
import com.jcaa.usersmanagement.domain.valueobject.ClientCode;
import java.util.Map;

/** Puerto de salida de la consulta 3: agregacion de los castings contratados por un cliente. */
public interface GetClientProfitabilityPort {
  QueryReport getClientProfitability(ClientCode clientCode, Map<String, String> filters);
}
