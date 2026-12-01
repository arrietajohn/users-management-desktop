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

    LIST_COLECCIONES(7, "List all collections"),
    FIND_COLECCION(8, "Find collection by number"),
    CREATE_COLECCION(9, "Create collection"),
    UPDATE_COLECCION(10, "Update collection"),
    DELETE_COLECCION(11, "Delete collection"),

    // Consulta 1: buscar obras por artista
    FIND_OBRAS_BY_ARTISTA(12, "Find works by artist"),

    // Consulta 2: buscar obras por género musical
    FIND_OBRAS_BY_GENERO(13, "Find works by musical genre"),

    // Consulta 3: buscar obras por año de edición
    FIND_OBRAS_BY_ANIO(14, "Find works by edition year"),

    // Consulta 4: consultar detalles de una colección
    FIND_DETALLE_COLECCION(15, "Find collection details"),

    // Consulta 5: consultar cantidad total de existencias
    FIND_TOTAL_EXISTENCIAS(16, "Find total stock"),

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