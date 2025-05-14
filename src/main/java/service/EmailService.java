package service;

import jakarta.mail.*;
import jakarta.mail.internet.*;

import java.util.Properties;

public class EmailService {

    public static boolean envoyerEmail(String to, String subject, String body) {
        final String from = "bilel.khabtani11@gmail.com"; // à remplacer
        final String password = "fhlzqucgppfagzaw"; // utiliser un mot de passe d'application

        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");

        Session session = Session.getInstance(props, new Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(from, password);
            }
        });

        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(from));
            message.setRecipients(
                    Message.RecipientType.TO, InternetAddress.parse(to));
            message.setSubject(subject);
            message.setText(body);

            Transport.send(message);
            return true;

        } catch (MessagingException e) {
            e.printStackTrace();
            return false;
        }
    }
    private static final String FROM_EMAIL = "bilel.khabtani11@gmail.com"; // Remplacez par votre email
    private static final String PASSWORD = "fhlzqucgppfagzaw"; // Remplacez par votre mot de passe d'application

    public static boolean sendVerificationEmail(String toEmail, String verificationCode) {
        // Configurer les propriétés pour Gmail
        Properties properties = new Properties();
        properties.put("mail.smtp.auth", "true");
        properties.put("mail.smtp.starttls.enable", "true");
        properties.put("mail.smtp.host", "smtp.gmail.com");
        properties.put("mail.smtp.port", "587");

        // Créer une session avec authentification
        Session session = Session.getInstance(properties, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(FROM_EMAIL, PASSWORD);
            }
        });

        try {
            // Créer un message
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(FROM_EMAIL));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));
            message.setSubject("Vérification de votre compte - Innova Health");

            // Créer un lien de vérification ou un code
            String verificationLink = "http://localhost:8080/verify?email=" + toEmail + "&code=" + verificationCode;
            // Contenu de l'email avec le code de vérification
            message.setText("Bonjour,\n\nMerci de vous être inscrit sur Innova Health. Voici votre code de vérification :\n\n" +
                    verificationCode + "\n\nVeuillez entrer ce code dans la page de vérification pour activer votre compte.\n\nCordialement,\nL'équipe Innova Health");

            // Envoyer l'email
            Transport.send(message);
            System.out.println("Email de vérification envoyé à : " + toEmail);
            return true;
        } catch (MessagingException e) {
            e.printStackTrace();
            return false;
        }
    }

}

