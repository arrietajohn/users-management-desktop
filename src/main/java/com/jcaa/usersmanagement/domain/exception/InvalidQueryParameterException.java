package com.jcaa.usersmanagement.domain.exception;

/** El filtro que escribio el usuario no es valido para la consulta elegida. */
public final class InvalidQueryParameterException extends DomainException {

  private InvalidQueryParameterException(final String message) {
    super(message);
  }

  public static InvalidQueryParameterException becauseRequired(final String label) {
    return new InvalidQueryParameterException("Debe indicar el filtro: " + label + ".");
  }

  public static InvalidQueryParameterException becauseNotPositiveNumber(final String value) {
    return new InvalidQueryParameterException(
        String.format("El id de la mesa debe ser un numero entero positivo. Valor recibido: '%s'.", value));
  }
}
