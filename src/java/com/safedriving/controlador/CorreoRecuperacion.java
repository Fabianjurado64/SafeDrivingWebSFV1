package com.safedriving.controlador;

import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import java.util.Properties;

public final class CorreoRecuperacion {

    private CorreoRecuperacion() {
    }

    public static void enviar(String destino, String enlace) throws MessagingException {
        var entorno = System.getenv();
        String servidor = entorno.getOrDefault("SAFEDRIVING_SMTP_HOST", "127.0.0.1");
        boolean local = "127.0.0.1".equals(servidor) || "localhost".equalsIgnoreCase(servidor);
        String puerto = entorno.getOrDefault("SAFEDRIVING_SMTP_PORT", local ? "1025" : "587");
        String remitente = entorno.getOrDefault(
                "SAFEDRIVING_SMTP_FROM", "recuperacion@safedriving.test");

        String usuario = entorno.get("SAFEDRIVING_SMTP_USER");
        String clave = entorno.get("SAFEDRIVING_SMTP_PASSWORD");
        boolean autenticado = usuario != null && !usuario.isBlank();

        Properties config = new Properties();
        config.setProperty("mail.smtp.host", servidor);
        config.setProperty("mail.smtp.port", puerto);
        config.setProperty("mail.smtp.auth", Boolean.toString(autenticado));
        config.setProperty("mail.smtp.connectiontimeout", "5000");
        config.setProperty("mail.smtp.timeout", "5000");
        config.setProperty("mail.smtp.writetimeout", "5000");

        if (!local) {
            boolean tlsImplicito = "465".equals(puerto);
            config.setProperty("mail.smtp.ssl.enable", Boolean.toString(tlsImplicito));
            config.setProperty("mail.smtp.starttls.enable", Boolean.toString(!tlsImplicito));
            config.setProperty("mail.smtp.starttls.required", Boolean.toString(!tlsImplicito));
            config.setProperty("mail.smtp.ssl.checkserveridentity", "true");
        }

        MimeMessage mensaje = new MimeMessage(Session.getInstance(config));
        mensaje.setFrom(new InternetAddress(remitente, true));
        mensaje.setRecipient(Message.RecipientType.TO, new InternetAddress(destino, true));
        mensaje.setSubject("Recuperar contraseña de Safe Driving", "UTF-8");
        mensaje.setText("""
                Abre este enlace para cambiar tu contraseña:

                %s

                El enlace vence en 30 minutos y se puede usar una sola vez.
                Si no solicitaste el cambio, puedes ignorar este correo.
                """.formatted(enlace), "UTF-8");

        if (autenticado) {
            Transport.send(mensaje, usuario, clave);
        } else {
            Transport.send(mensaje);
        }
    }
}