package com.jcaa.usersmanagement.application.port.out;

import com.jcaa.usersmanagement.domain.model.QueryReport;
import java.util.Map;

/** Puerto de salida de la consulta 5: castings presenciales con su cantidad de fases y pruebas. */
public interface FindPresentialCastingsWithTestsPort {
  QueryReport findPresentialCastingsWithTests(int minimumTests, Map<String, String> filters);
}
