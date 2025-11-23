package com.library.common.email;

import java.util.Properties;

import com.library.common.config.Config;

import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeBodyPart;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeMultipart;

public class EmailService {

    private static final String FROM = Config.get("mail.smtp.username");
    private static final String PASSWORD = Config.get("mail.smtp.password");

    private static Session getSession() {

        Properties props = new Properties();

        props.put("mail.smtp.auth", true);
        props.put("mail.smtp.starttls.enable", true);
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");

        return Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(FROM, PASSWORD);
            }
        });
    }

    public static void sendEmail(String to, String subject, String html) {
        try {
            Session session = getSession();

            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(FROM));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to));
            message.setSubject(subject);

            MimeBodyPart bodyPart = new MimeBodyPart();
            bodyPart.setContent(html, "text/html");

            MimeMultipart multipart = new MimeMultipart();
            multipart.addBodyPart(bodyPart);

            message.setContent(multipart);

            Transport.send(message);

            System.out.println("Email enviado a " + to);

        } catch (MessagingException e) {
            throw new RuntimeException("Error enviando correo: " + e.getMessage());
        }
    }

    public static void sendEmailAsync(String to, String subject, String html) {
        new Thread(() -> {
            try {
                sendEmail(to, subject, html);
            } catch (Exception e) {
                System.err.println("Error enviando email async: " + e.getMessage());
            }
        }).start();
    }
}