package tn.esprit.utils;

import javax.mail.*;
import javax.mail.internet.*;
import java.io.File;
import java.time.LocalDate;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

public class EmailSender {
    private static final String SMTP_HOST = "longevityplus.store";
    private static final int SMTP_PORT = 465;
    private static final String SMTP_USERNAME = "yassmine@longevityplus.store";
    private static final String SMTP_PASSWORD = "YassmineYassmine123";

    private static final Logger logger = Logger.getLogger(EmailSender.class.getName());

    public static boolean sendReclamationConfirmation(String recipientEmail, String clientName,
                                                      String reclamationType, String reclamationDetails) {
        try {
            // Configure properties
            Properties props = new Properties();
            props.put("mail.smtp.host", SMTP_HOST);
            props.put("mail.smtp.port", SMTP_PORT);
            props.put("mail.smtp.auth", "true");
            props.put("mail.smtp.socketFactory.port", SMTP_PORT);
            props.put("mail.smtp.socketFactory.class", "javax.net.ssl.SSLSocketFactory");
            props.put("mail.smtp.starttls.enable", "true");
            props.put("mail.debug", "true");

            // Create session
            Session session = Session.getInstance(props,
                    new Authenticator() {
                        protected PasswordAuthentication getPasswordAuthentication() {
                            return new PasswordAuthentication(SMTP_USERNAME, SMTP_PASSWORD);
                        }
                    });

            // Create message
            MimeMessage message = new MimeMessage(session);
            message.setFrom(new InternetAddress(SMTP_USERNAME));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(recipientEmail));
            message.setSubject("Confirmation de votre réclamation #" + System.currentTimeMillis());

            // HTML content
            MimeBodyPart htmlPart = new MimeBodyPart();
            htmlPart.setContent(buildReclamationEmailContent(clientName, reclamationType, reclamationDetails),
                    "text/html; charset=utf-8");

            Multipart multipart = new MimeMultipart();
            multipart.addBodyPart(htmlPart);
            message.setContent(multipart);

            // Send email
            Transport.send(message);
            logger.info("Reclamation confirmation email sent to " + recipientEmail);

            return true;

        } catch (Exception e) {
            logger.log(Level.SEVERE, "Failed to send reclamation confirmation email", e);
            return false;
        }
    }

    private static String buildReclamationEmailContent(String clientName, String reclamationType, String reclamationDetails) {
        return "<!DOCTYPE html>" +
                "<html>" +
                "<head>" +
                "  <meta charset='UTF-8'>" +
                "  <title>Confirmation de réclamation</title>" +
                "  <style>" +
                "    body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; }" +
                "    .container { max-width: 600px; margin: 0 auto; padding: 20px; }" +
                "    .header { background-color: #00b8bb; padding: 20px; text-align: center; color: white; }" +
                "    .content { padding: 20px; background-color: #f9f9f9; }" +
                "    .details { background-color: white; padding: 15px; margin: 15px 0; border-left: 4px solid #00b8bb; }" +
                "    .footer { text-align: center; padding: 10px; font-size: 12px; color: #777; }" +
                "    .type-badge { display: inline-block; padding: 3px 8px; background-color: #00b8bb; color: white; border-radius: 4px; }" +
                "  </style>" +
                "</head>" +
                "<body>" +
                "  <div class='container'>" +
                "    <div class='header'>" +
                "      <h1>Confirmation de réception</h1>" +
                "    </div>" +
                "    <div class='content'>" +
                "      <p>Bonjour " + clientName + ",</p>" +
                "      <p>Nous accusons réception de votre réclamation. Voici les détails :</p>" +
                "      <div class='details'>" +
                "        <p><strong>Type:</strong> <span class='type-badge'>" + reclamationType + "</span></p>" +
                "        <p><strong>Détails:</strong><br>" + reclamationDetails.replace("\n", "<br>") + "</p>" +
                "      </div>" +
                "      <p>Nous traitons votre demande dans les meilleurs délais. Vous recevrez une réponse sous peu.</p>" +
                "      <p>Cordialement,<br>L'équipe PIDEV</p>" +
                "    </div>" +
                "    <div class='footer'>" +
                "      <p>© " + LocalDate.now().getYear() + " PIDEV. Tous droits réservés.</p>" +
                "    </div>" +
                "  </div>" +
                "</body>" +
                "</html>";
    }
} 