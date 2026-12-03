package com.jcaa.usersmanagement.application.port.out;

import com.jcaa.usersmanagement.domain.model.QueryReport;
import com.jcaa.usersmanagement.domain.valueobject.ClientCode;
import java.util.Map;

/** Puerto de salida de la consulta 1: castings de un cliente (cruce CLIENTE - CASTING). */
public interface FindCastingsByClientPort {
  QueryReport findCastingsByClient(ClientCode clientCode, Map<String, String> filters);
}
