package controller;

import entities.InscriptionFormation;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import services.ServiceInscriptionFormation;

import javax.mail.*;
import javax.mail.internet.*;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.Properties;
import java.util.ResourceBundle;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Text;

import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.checkout.Session;
import com.stripe.param.checkout.SessionCreateParams;

public class inscriptionController implements Initializable {

    @FXML private Button btnAddInscription;
    @FXML private Button btnClearInscription;
    @FXML private AnchorPane inscriptionPane;
    @FXML private TextField txtEmail;
    @FXML private TextField txtNomm;
    @FXML private TextField txtPrenom;
    @FXML private Label statusLabel;
    @FXML private TextField txtTelephone;

    private int idFor;
    private final ExecutorService emailExecutor = Executors.newSingleThreadExecutor();

    // Configuration Stripe
    private static final String STRIPE_SECRET_KEY = "sk_test_51RHsVv2LbBvauzcrqRO0GvCZZQn1u2QzMDfRCFtbzzjjrCJpeNDkVEEs0XcJ1I7afJDxaVu95QB11JfFJIFHd0dJ00RdJM2diE";
    private static final String STRIPE_PUBLISHABLE_KEY = "pk_test_51RHsVv2LbBvauzcrgzzyT7scSMY3SPTpWs6aalb2GjMMprIdZL121UKNjR6k79jPrOQsQoRHHibcJVyDb0GH8laC00kRvrNVtK";
    private static final String SUCCESS_URL = "http://yourdomain.com/success?session_id={CHECKOUT_SESSION_ID}";
    private static final String CANCEL_URL = "http://yourdomain.com/cancel";
    private static final double FORMATION_PRICE = 99.99; // Prix de la formation en USD

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        Stripe.apiKey = STRIPE_SECRET_KEY;
    }

    @FXML
    public void AjoutInscriptions(ActionEvent event) {
        if (event.getSource() == btnAddInscription) {
            String nom = txtNomm.getText();
            String prenom = txtPrenom.getText();
            String email = txtEmail.getText();
            String telephone = txtTelephone.getText();

            if (nom.isEmpty() || prenom.isEmpty() || email.isEmpty() || telephone.isEmpty() || idFor == 0) {
                showAlert(Alert.AlertType.WARNING, "Information manquante", "Vous devez remplir tous les champs.");
            } else if (!isValidEmail(email)) {
                showAlert(Alert.AlertType.ERROR, "Email invalide", "Veuillez saisir une adresse email valide.");
            } else if (!isValidPhone(telephone)) {
                showAlert(Alert.AlertType.ERROR, "Téléphone invalide", "Le numéro de téléphone doit contenir exactement 8 chiffres.");
            } else {
                try {
                    // Créer la session Stripe
                    String paymentUrl = createStripePaymentSession(email, nom + " " + prenom);

                    // Ajouter l'inscription en base
                    addinscription();

                    // Envoyer l'email avec le lien de paiement
                    sendConfirmationEmail(nom, prenom, email, paymentUrl);

                    showAlert(Alert.AlertType.CONFIRMATION, "Ajouté avec succès",
                            "Votre Inscription a été ajoutée. Un email avec le lien de paiement a été envoyé.");
                    clearFieldInscription();
                } catch (Exception e) {
                    showAlert(Alert.AlertType.ERROR, "Erreur", "Une erreur est survenue: " + e.getMessage());
                    e.printStackTrace();
                }
            }
        }

        if (event.getSource() == btnClearInscription) {
            clearFieldInscription();
        }
    }

    private String createStripePaymentSession(String customerEmail, String customerName) throws StripeException {
        SessionCreateParams params = SessionCreateParams.builder()
                .addPaymentMethodType(SessionCreateParams.PaymentMethodType.CARD)
                .setMode(SessionCreateParams.Mode.PAYMENT)
                .setSuccessUrl(SUCCESS_URL)
                .setCancelUrl(CANCEL_URL)
                .setCustomerEmail(customerEmail)
                .addLineItem(
                        SessionCreateParams.LineItem.builder()
                                .setQuantity(1L)
                                .setPriceData(
                                        SessionCreateParams.LineItem.PriceData.builder()
                                                .setCurrency("usd")
                                                .setUnitAmount((long)(FORMATION_PRICE * 100)) // en cents
                                                .setProductData(
                                                        SessionCreateParams.LineItem.PriceData.ProductData.builder()
                                                                .setName("Formation Novena Health")
                                                                .build())
                                                .build())
                                .build())
                .build();

        Session session = Session.create(params);
        return session.getUrl();
    }

    private void sendConfirmationEmail(String nom, String prenom, String recipientEmail, String paymentUrl) {
        final String senderEmail = "dhiaayadi25@gmail.com";
        final String senderPassword = "dgbujhjrrwonadnc";

        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");

        javax.mail.Session session = javax.mail.Session.getInstance(props, new javax.mail.Authenticator() {
            @Override
            protected javax.mail.PasswordAuthentication getPasswordAuthentication() {
                return new javax.mail.PasswordAuthentication(senderEmail, senderPassword);
            }
        });

        emailExecutor.submit(() -> {
            try {
                // Générer le QR code avec le lien Stripe
                String qrCodePath = generateQRCode(paymentUrl, "stripe_payment_" + recipientEmail);

                // Générer le PDF de confirmation
                String pdfPath = generateConfirmationPDF(nom, prenom, recipientEmail, paymentUrl);

                Message message = new MimeMessage(session);
                message.setFrom(new InternetAddress(senderEmail));
                message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(recipientEmail));
                message.setSubject("Confirmation d'inscription et paiement - Novena Health");

                // Créer le contenu du message
                MimeBodyPart textPart = new MimeBodyPart();
                String emailContent = "Cher(e) " + prenom + " " + nom + ",\n\n" +
                        "Nous vous confirmons votre inscription à notre formation.\n\n" +
                        "Pour finaliser votre inscription, veuillez effectuer le paiement de " + FORMATION_PRICE + " USD " +
                        "en cliquant sur le lien suivant ou en scannant le QR code ci-joint :\n" +
                        paymentUrl + "\n\n" +
                        "Cordialement,\n" +
                        "L'équipe Novena Health";
                textPart.setText(emailContent);

                // Ajouter le QR code en pièce jointe
                MimeBodyPart qrCodePart = new MimeBodyPart();
                qrCodePart.attachFile(qrCodePath);

                // Ajouter le PDF en pièce jointe
                MimeBodyPart pdfPart = new MimeBodyPart();
                pdfPart.attachFile(pdfPath);

                // Créer le multipart
                Multipart multipart = new MimeMultipart();
                multipart.addBodyPart(textPart);
                multipart.addBodyPart(qrCodePart);
                multipart.addBodyPart(pdfPart);

                message.setContent(multipart);
                Transport.send(message);

                System.out.println("Email envoyé avec succès à : " + recipientEmail);

                // Supprimer les fichiers temporaires
                new File(qrCodePath).delete();
                new File(pdfPath).delete();
            } catch (Exception e) {
                Platform.runLater(() -> statusLabel.setText("Erreur lors de l'envoi de l'email"));
                e.printStackTrace();
            }
        });
    }

    private String generateQRCode(String text, String filename) throws WriterException, IOException {
        String qrCodePath = filename + ".png";
        QRCodeWriter qrCodeWriter = new QRCodeWriter();
        BitMatrix bitMatrix = qrCodeWriter.encode(text, BarcodeFormat.QR_CODE, 200, 200);
        MatrixToImageWriter.writeToPath(bitMatrix, "PNG", new File(qrCodePath).toPath());
        return qrCodePath;
    }

    private String generateConfirmationPDF(String nom, String prenom, String email, String paymentUrl) throws IOException {
        String pdfPath = "confirmation_" + email + ".pdf";
        PdfWriter writer = new PdfWriter(pdfPath);
        PdfDocument pdf = new PdfDocument(writer);
        Document document = new Document(pdf);

        document.add(new Paragraph(new Text("Confirmation d'Inscription - Novena Health").setBold().setFontSize(16)));
        document.add(new Paragraph("Nom: " + nom));
        document.add(new Paragraph("Prénom: " + prenom));
        document.add(new Paragraph("Email: " + email));
        document.add(new Paragraph("Formation ID: " + idFor));
        document.add(new Paragraph("\nPrix de la formation: " + FORMATION_PRICE + " USD"));
        document.add(new Paragraph("Lien de paiement: " + paymentUrl));
        document.add(new Paragraph("\nMerci pour votre inscription à notre formation."));
        document.add(new Paragraph("Veuillez effectuer le paiement pour finaliser votre inscription."));

        document.close();
        return pdfPath;
    }

    // Les autres méthodes restent identiques (clearFieldInscription, addinscription, isValidEmail, isValidPhone, showAlert, setIdFor, filterWords)
    @FXML
    void clearFieldInscription() {
        txtNomm.clear();
        txtPrenom.clear();
        txtTelephone.clear();
        txtEmail.clear();
    }

    private void addinscription() {
        String nom = filterWords(txtNomm.getText());
        String prenom = filterWords(txtPrenom.getText());
        String email = filterWords(txtEmail.getText());
        String telephone = txtTelephone.getText();

        InscriptionFormation i = new InscriptionFormation(this.idFor, nom, prenom, email, telephone);
        ServiceInscriptionFormation si = new ServiceInscriptionFormation();
        si.ajouter(i);
    }

    private boolean isValidEmail(String email) {
        String emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$";
        return email.matches(emailRegex);
    }

    private boolean isValidPhone(String phone) {
        return phone.matches("\\d{8}");
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public void setIdFor(int idFor) {
        this.idFor = idFor;
        System.out.println("Received idFor: " + idFor);
    }

    public static String filterWords(String text) {
        String[] filterWords = {"ahla", "word2", "word3"};
        String[] data = text.split("\\s+");
        String str = "";
        for (String s : data) {
            boolean g = false;
            for (String lib : filterWords) {
                if (s.equals(lib)) {
                    String t = "";
                    for (int i = 0; i < s.length(); i++) t += "*";
                    str += t + " ";
                    g = true;
                    break;
                }
            }
            if (!g) str += s + " ";
        }
        return str.trim();
    }
}