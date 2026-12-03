package com.jcaa.usersmanagement.application.port.out;

import com.jcaa.usersmanagement.domain.model.QueryReport;
import java.util.Map;

/** Puerto de salida de la consulta 4: resultados de pruebas de un candidato. */
public interface FindCandidatePerformancePort {
  QueryReport findCandidatePerformance(String candidateCode, Map<String, String> filters);
}
