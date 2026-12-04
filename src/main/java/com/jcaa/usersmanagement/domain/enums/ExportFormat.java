package com.jcaa.usersmanagement.domain.enums;

import java.util.Optional;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** Formatos en los que se puede exportar el resultado de una consulta. */
@Getter
@RequiredArgsConstructor
public enum ExportFormat {
  JSON(1, "JSON", "json"),
  EXCEL(2, "Excel", "xlsx"),
  PDF(3, "PDF", "pdf");

  private final int number;
  private final String displayName;
  private final String extension;

  public static Optional<ExportFormat> fromNumber(final int number) {
    for (final ExportFormat format : values()) {
      if (format.number == number) {
        return Optional.of(format);
      }
    }
    return Optional.empty();
  }
}
