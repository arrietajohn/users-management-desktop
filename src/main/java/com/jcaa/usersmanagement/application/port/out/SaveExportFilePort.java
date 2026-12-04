package com.jcaa.usersmanagement.application.port.out;

/** Guarda el contenido exportado y retorna donde quedo (por ejemplo la ruta del archivo). */
public interface SaveExportFilePort {

  /**
   * @throws com.jcaa.usersmanagement.domain.exception.ReportExportException si no se pudo guardar
   */
  String save(String fileName, byte[] content);
}
