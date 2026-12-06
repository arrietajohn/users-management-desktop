package com.jcaa.usersmanagement.application.port.in;

import com.jcaa.usersmanagement.domain.model.ConsultaCeaResultado;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

/** Puerto de entrada: consultas, exportación y notificación de reportes del CEA. */
public interface CeaReportUseCase {

  ConsultaCeaResultado consultarObrasPorGenero(String genero);

  ConsultaCeaResultado consultarEdicionesPorAnio(int anio);

  ConsultaCeaResultado consultarPistasPorCd(String claveCd);

  ConsultaCeaResultado consultarResumenPistasPorCd();

  ConsultaCeaResultado consultarVentasPorPeriodo(LocalDate desde, LocalDate hasta);

  /** Formatos de exportación registrados (JSON, EXCEL, PDF). */
  List<String> formatosDisponibles();

  /** Exporta el resultado con la estrategia del formato indicado y devuelve el archivo creado. */
  Path exportar(ConsultaCeaResultado resultado, String formato);

  /** Envía por correo el nombre de la consulta, la fecha, el formato y la cantidad de registros. */
  void notificarReporte(ConsultaCeaResultado resultado, String formato, String correoDestino);
}
