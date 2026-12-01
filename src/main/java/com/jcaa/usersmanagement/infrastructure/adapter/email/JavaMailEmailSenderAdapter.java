package com.jcaa.usersmanagement.infrastructure.adapter.email;

import com.jcaa.usersmanagement.application.port.out.EmailSenderPort;
import com.jcaa.usersmanagement.domain.exception.EmailSenderException;
import com.jcaa.usersmanagement.domain.model.EmailDestinationModel;
import lombok.extern.java.Log;

import javax.mail.*;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.TrustManager;
import javax.net.ssl.TrustManagerFactory;
import javax.net.ssl.X509TrustManager;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.security.GeneralSecurityException;
import java.security.KeyStore;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;
import java.util.logging.Level;

@Log
public final class JavaMailEmailSenderAdapter implements EmailSenderPort {

  private static final String MAIL_SMTP_HOST = "mail.smtp.host";
  private static final String MAIL_SMTP_PORT = "mail.smtp.port";
  private static final String MAIL_SMTP_AUTH = "mail.smtp.auth";
  private static final String MAIL_SMTP_STARTTLS = "mail.smtp.starttls.enable";
  private static final String MAIL_SMTP_SSL_SOCKET_FACTORY = "mail.smtp.ssl.socketFactory";
  private static final String MAIL_SMTP_SSL_CHECK_IDENTITY = "mail.smtp.ssl.checkserveridentity";
  private static final String CONTENT_TYPE_HTML = "text/html; charset=UTF-8";
  private static final String CHARSET_UTF8 = "UTF-8";
  private static final String SENDER_EMAIL_LOG = "Correo enviado exitosamente a: {0}";

  private final Session mailSession;
  private final String fromAddress;
  private final String fromName;

  public JavaMailEmailSenderAdapter(final SmtpConfig config) {
    this.fromAddress = config.fromAddress();
    this.fromName = config.fromName();
    this.mailSession = buildSession(config);
  }

  @Override
  public void send(final EmailDestinationModel destination) {
    try {
      final MimeMessage message = buildMessage(destination);
      Transport.send(message);
      log.log(Level.INFO, SENDER_EMAIL_LOG, destination.getDestinationEmail());
    } catch (final MessagingException | UnsupportedEncodingException exception) {
      throw EmailSenderException.becauseSmtpFailed(
          destination.getDestinationEmail(), exception.getMessage());
    }
  }

  private MimeMessage buildMessage(final EmailDestinationModel destination)
      throws MessagingException, UnsupportedEncodingException {
    final MimeMessage message = new MimeMessage(mailSession);
    message.setFrom(new InternetAddress(fromAddress, fromName, CHARSET_UTF8));
    message.addRecipient(
        Message.RecipientType.TO,
        new InternetAddress(
            destination.getDestinationEmail(), destination.getDestinationName(), CHARSET_UTF8));
    message.setSubject(destination.getSubject(), CHARSET_UTF8);
    message.setContent(destination.getBody(), CONTENT_TYPE_HTML);
    return message;
  }

  private static Session buildSession(final SmtpConfig config) {
    final Properties properties = buildSmtpProperties(config);
    return Session.getInstance(
        properties,
        new Authenticator() {
          @Override
          protected PasswordAuthentication getPasswordAuthentication() {
            return new PasswordAuthentication(config.username(), config.password());
          }
        });
  }

  private static Properties buildSmtpProperties(final SmtpConfig config) {
    final Properties properties = new Properties();
    properties.put(MAIL_SMTP_HOST, config.host());
    properties.put(MAIL_SMTP_PORT, String.valueOf(config.port()));
    properties.put(MAIL_SMTP_AUTH, "true");
    properties.put(MAIL_SMTP_STARTTLS, "true");
    properties.put(MAIL_SMTP_SSL_CHECK_IDENTITY, "true");
    final SSLSocketFactory socketFactory = buildWindowsAwareSslSocketFactory();
    if (socketFactory != null) {
      properties.put(MAIL_SMTP_SSL_SOCKET_FACTORY, socketFactory);
    }
    return properties;
  }

  private static SSLSocketFactory buildWindowsAwareSslSocketFactory() {
    try {
      final List<X509TrustManager> trustManagers = new ArrayList<>();
      addTrustManagers(trustManagers, null);
      addWindowsRootTrustManagers(trustManagers);
      if (trustManagers.isEmpty()) {
        return null;
      }
      final SSLContext context = SSLContext.getInstance("TLS");
      context.init(null, new TrustManager[] {compositeTrustManager(trustManagers)}, null);
      return context.getSocketFactory();
    } catch (final GeneralSecurityException exception) {
      log.log(Level.WARNING, "No se pudo inicializar el SSLSocketFactory personalizado: {0}", exception.getMessage());
      return null;
    }
  }

  private static void addWindowsRootTrustManagers(final List<X509TrustManager> target) {
    try {
      final KeyStore windowsRoot = KeyStore.getInstance("Windows-ROOT");
      windowsRoot.load(null, null);
      addTrustManagers(target, windowsRoot);
    } catch (final GeneralSecurityException | IOException ignored) {
    }
  }

  private static void addTrustManagers(
      final List<X509TrustManager> target, final KeyStore keyStore)
      throws GeneralSecurityException {
    final TrustManagerFactory factory =
        TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
    factory.init(keyStore);
    for (final TrustManager manager : factory.getTrustManagers()) {
      if (manager instanceof X509TrustManager x509) {
        target.add(x509);
      }
    }
  }

  private static X509TrustManager compositeTrustManager(final List<X509TrustManager> delegates) {
    return new X509TrustManager() {
      @Override
      public void checkClientTrusted(final X509Certificate[] chain, final String authType)
          throws CertificateException {
        checkAll(tm -> tm.checkClientTrusted(chain, authType));
      }

      @Override
      public void checkServerTrusted(final X509Certificate[] chain, final String authType)
          throws CertificateException {
        checkAll(tm -> tm.checkServerTrusted(chain, authType));
      }

      @Override
      public X509Certificate[] getAcceptedIssuers() {
        return delegates.stream()
            .flatMap(tm -> Arrays.stream(tm.getAcceptedIssuers()))
            .toArray(X509Certificate[]::new);
      }

      private void checkAll(final TrustCheck check) throws CertificateException {
        CertificateException lastFailure = null;
        for (final X509TrustManager delegate : delegates) {
          try {
            check.verify(delegate);
            return;
          } catch (final CertificateException exception) {
            lastFailure = exception;
          }
        }
        if (lastFailure != null) {
          throw lastFailure;
        }
      }
    };
  }

  @FunctionalInterface
  private interface TrustCheck {
    void verify(X509TrustManager trustManager) throws CertificateException;
  }
}
