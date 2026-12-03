package com.jcaa.usersmanagement.application.port.out;

import com.jcaa.usersmanagement.domain.model.QueryReport;
import java.time.LocalDate;
import java.util.Map;

/**
 * Puerto de salida de la consulta 2. El servicio convierte el rango de edad en un rango de fechas
 * de nacimiento, asi el adaptador solo filtra por fechas y sexo.
 */
public interface FindCandidatesByBirthDateAndGenderPort {
  QueryReport findCandidatesByBirthDateAndGender(
      LocalDate bornFrom, LocalDate bornTo, String gender, Map<String, String> filters);
}
