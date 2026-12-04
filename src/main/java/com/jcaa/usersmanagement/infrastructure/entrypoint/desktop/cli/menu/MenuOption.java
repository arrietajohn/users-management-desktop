package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.menu;

import java.util.Optional;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum MenuOption {

  LIST_USERS(1, "List all users"),
  FIND_USER(2, "Find user by ID"),
  CREATE_USER(3, "Create user"),
  UPDATE_USER(4, "Update user"),
  DELETE_USER(5, "Delete user"),
  LOGIN(6, "Login"),
  LIST_CLIENTS(7, "List all clients"),
  FIND_CLIENT(8, "Find client by code"),
  CREATE_CLIENT(9, "Create client"),
  UPDATE_CLIENT(10, "Update client"),
  DELETE_CLIENT(11, "Delete client"),
  CEA_CASTINGS_BY_CLIENT(12, "Consulta 1: castings contratados por un cliente"),
  CEA_CANDIDATES_BY_AGE_AND_GENDER(13, "Consulta 2: candidatos por edad y sexo"),
  CEA_CLIENT_PROFITABILITY(14, "Consulta 3: rentabilidad de un cliente"),
  CEA_CANDIDATE_PERFORMANCE(15, "Consulta 4: desempeno historico de un candidato"),
  CEA_PRESENTIAL_CASTINGS_WITH_TESTS(16, "Consulta 5: castings presenciales con pruebas"),
  EXIT(0, "Exit");

  private final int number;
  private final String description;

  public static Optional<MenuOption> fromNumber(final int number) {
    for (final MenuOption option : values()) {
      if (option.number == number) {
        return Optional.of(option);
      }
    }
    return Optional.empty();
  }
}

