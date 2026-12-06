package com.jcaa.usersmanagement.application.service;

import com.jcaa.usersmanagement.application.port.out.EmailSenderPort;
import com.jcaa.usersmanagement.domain.model.ConsultaCeaResultado;
import com.jcaa.usersmanagement.domain.model.EmailDestinationModel;
import java.time.format.DateTimeFormatter;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Notifica por correo que se generó un reporte. Reutiliza {@link EmailSenderPort}; el correo solo
 * lleva el nombre de la consulta, la fecha, el formato y la cantidad de registros (nunca datos
 * sensibles ni credenciales).
 */
public final class ReportNotificationService {

  private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
  private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
  private static final String NOMBRE_DESTINATARIO = "Destinatario de reportes";

  private final EmailSenderPort emailSenderPort;

  public ReportNotificationService(final EmailSenderPort emailSenderPort) {
    this.emailSenderPort = Objects.requireNonNull(emailSenderPort);
  }

  /**
   * @throws IllegalArgumentException si el correo no es válido
   * @throws com.jcaa.usersmanagement.domain.exception.EmailSenderException si el SMTP falla
   */
  public void notificar(
      final ConsultaCeaResultado resultado, final String formato, final String correoDestino) {
    if (correoDestino == null || !EMAIL.matcher(correoDestino.trim()).matches()) {
      throw new IllegalArgumentException("El correo de destino no es válido.");
    }
    final EmailDestinationModel destino =
        new EmailDestinationModel(
            correoDestino.trim(),
            NOMBRE_DESTINATARIO,
            "Reporte generado: " + resultado.nombreConsulta(),
            construirCuerpo(resultado, formato));
    emailSenderPort.send(destino);
  }

  private static String construirCuerpo(final ConsultaCeaResultado resultado, final String formato) {
    return "<html><body style=\"font-family:Arial,sans-serif\">"
        + "<h2>Reporte generado — CEA Álbum Musical</h2>"
        + "<table cellpadding=\"6\" border=\"1\" style=\"border-collapse:collapse\">"
        + fila("Consulta", resultado.nombreConsulta())
        + fila("Fecha", resultado.generadoEn().format(FECHA))
        + fila("Formato", formato)
        + fila("Registros", String.valueOf(resultado.cantidadRegistros()))
        + "</table></body></html>";
  }

  private static String fila(final String etiqueta, final String valor) {
    return "<tr><td><b>" + escapar(etiqueta) + "</b></td><td>" + escapar(valor) + "</td></tr>";
  }

  static String escapar(final String texto) {
    return texto
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;");
  }
}
