package com.jcaa.usersmanagement.infrastructure.adapter.export;

import com.jcaa.usersmanagement.application.port.out.SaveExportFilePort;
import com.jcaa.usersmanagement.domain.exception.ReportExportException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

/** Guarda los archivos exportados en una carpeta local (por defecto {@code exports/}). */
public final class LocalExportFileStorage implements SaveExportFilePort {

  private final Path directory;

  public LocalExportFileStorage(final Path directory) {
    this.directory = Objects.requireNonNull(directory, "directory must not be null");
  }

  @Override
  public String save(final String fileName, final byte[] content) {
    final Path target = directory.resolve(fileName).normalize();
    if (!target.startsWith(directory.normalize())) {
      throw new IllegalArgumentException("file name must not leave the export directory");
    }
    try {
      Files.createDirectories(directory);
      Files.write(target, content);
      return target.toAbsolutePath().toString();
    } catch (final IOException exception) {
      throw ReportExportException.becauseSaveFailed(fileName, exception);
    }
  }
}
