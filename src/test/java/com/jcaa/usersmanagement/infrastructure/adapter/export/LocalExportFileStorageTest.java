package com.jcaa.usersmanagement.infrastructure.adapter.export;

import static org.junit.jupiter.api.Assertions.*;

import com.jcaa.usersmanagement.domain.exception.ReportExportException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

@DisplayName("LocalExportFileStorage")
class LocalExportFileStorageTest {

  @TempDir Path tempDir;

  @Test
  @DisplayName("crea la carpeta si no existe y guarda el archivo")
  void shouldCreateDirectoryAndSaveFile() throws IOException {
    final Path exports = tempDir.resolve("exports");
    final LocalExportFileStorage storage = new LocalExportFileStorage(exports);

    final String location = storage.save("consulta1.json", new byte[] {7, 8});

    final Path saved = exports.resolve("consulta1.json");
    assertEquals(saved.toAbsolutePath().toString(), location);
    assertArrayEquals(new byte[] {7, 8}, Files.readAllBytes(saved));
  }

  @Test
  @DisplayName("no permite nombres de archivo que salgan de la carpeta de exportacion")
  void shouldRejectPathTraversal() {
    final LocalExportFileStorage storage = new LocalExportFileStorage(tempDir.resolve("exports"));

    assertThrows(
        IllegalArgumentException.class, () -> storage.save("../fuera.json", new byte[] {1}));
  }

  @Test
  @DisplayName("si no se puede escribir lanza ReportExportException")
  void shouldWrapIoErrors() throws IOException {
    // Un archivo con el nombre de la carpeta impide crearla.
    final Path blocked = Files.createFile(tempDir.resolve("blocked"));
    final LocalExportFileStorage storage = new LocalExportFileStorage(blocked);

    final ReportExportException exception =
        assertThrows(ReportExportException.class, () -> storage.save("a.json", new byte[] {1}));
    assertTrue(exception.getMessage().contains("a.json"));
  }
}
