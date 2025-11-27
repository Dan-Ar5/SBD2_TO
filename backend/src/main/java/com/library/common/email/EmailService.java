package com.library.common.email;

import java.util.Properties;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import com.library.common.config.Config;
import jakarta.mail.*;
import jakarta.mail.internet.*;

public class EmailService {

    private static final String USERNAME = Config.get("mail.smtp.username");
    private static final String PASSWORD = Config.get("mail.smtp.password");
    private static final String HOST = Config.get("mail.smtp.host", "smtp.gmail.com");
    private static final String PORT = Config.get("mail.smtp.port", "587");

    private static final ExecutorService executor = Executors.newFixedThreadPool(5);

    private static Session getSession() {
        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", HOST);
        props.put("mail.smtp.port", PORT);
        props.put("mail.smtp.ssl.trust", HOST);

        return Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(USERNAME, PASSWORD);
            }
        });
    }

    public static void sendEmailAsync(String to, String subject, String htmlContent) {
        executor.submit(() -> {
            try {
                Message message = new MimeMessage(getSession());
                message.setFrom(new InternetAddress(USERNAME));
                message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to));
                message.setSubject(subject);
                message.setContent(htmlContent, "text/html; charset=utf-8");

                Transport.send(message);
            } catch (Exception e) {
                System.err.println("Error enviando correo a " + to + ": " + e.getMessage());
                e.printStackTrace();
            }
        });
    }
}