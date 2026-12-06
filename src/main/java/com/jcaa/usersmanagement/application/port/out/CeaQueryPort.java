package com.jcaa.usersmanagement.application.port.out;

import com.jcaa.usersmanagement.domain.model.ConsultaCeaResultado;
import java.time.LocalDate;

/** Puerto de salida: consultas del CEA "Álbum musical" sobre la base de datos relacional. */
public interface CeaQueryPort {

  /** C1 - Obras de un género musical (filtro parametrizado). */
  ConsultaCeaResultado consultarObrasPorGenero(String genero);

  /** C2 - Ediciones realizadas en un año (JOIN obra + discográfica, filtro parametrizado). */
  ConsultaCeaResultado consultarEdicionesPorAnio(int anio);

  /** C3 - Pistas de un CD individual (JOIN pista + CD + obra, filtro parametrizado). */
  ConsultaCeaResultado consultarPistasPorCd(String claveCd);

  /** C4 - Total de pistas y duración por CD individual (agregación COUNT/SUM + GROUP BY). */
  ConsultaCeaResultado consultarResumenPistasPorCd();

  /** C5 - Unidades e ingresos vendidos por obra en un período (agregación + filtro de fechas). */
  ConsultaCeaResultado consultarVentasPorPeriodo(LocalDate desde, LocalDate hasta);
}
