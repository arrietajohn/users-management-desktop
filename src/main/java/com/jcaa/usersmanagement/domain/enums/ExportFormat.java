package com.jcaa.usersmanagement.domain.enums;

import java.util.Optional;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** Formatos a los que se puede exportar el resultado de una consulta. */
@Getter
@RequiredArgsConstructor
public enum ExportFormat {
  JSON(1, "JSON", "json"),
  EXCEL(2, "Excel", "xlsx"),
  PDF(3, "PDF", "pdf");

  private final int menuNumber;
  private final String label;
  private final String extension;

  public static Optional<ExportFormat> fromMenuNumber(final int number) {
    for (final ExportFormat format : values()) {
      if (format.menuNumber == number) {
        return Optional.of(format);
      }
    }
    return Optional.empty();
  }
}
