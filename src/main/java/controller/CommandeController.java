package controller;

import entite.Offre;
import entite.commande;
import service.commandeService;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;

import javax.mail.*;
import javax.mail.internet.*;
import java.net.URLDecoder;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.io.File;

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

public class CommandeController {

    @FXML private TextField nomField;
    @FXML private TextField prenomField;
    @FXML private TextField emailField;
    @FXML private TextField adresseField;
    @FXML private TextArea remarquesArea;
    @FXML private VBox cartItemsList;
    @FXML private Label totalLabel;
    @FXML private Button confirmButton;
    @FXML private WebView mapView;

    private Map<Offre, Integer> cartItems;
    private commandeService commandeService;
    private double totalPrice;
    private double selectedLatitude;
    private double selectedLongitude;
    private final ExecutorService emailExecutor = Executors.newSingleThreadExecutor();

    // Configuration Stripe
    private static final String STRIPE_SECRET_KEY = "sk_test_51RHsVv2LbBvauzcrqRO0GvCZZQn1u2QzMDfRCFtbzzjjrCJpeNDkVEEs0XcJ1I7afJDxaVu95QB11JfFJIFHd0dJ00RdJM2diE";
    private static final String STRIPE_PUBLISHABLE_KEY = "pk_test_51RHsVv2LbBvauzcrgzzyT7scSMY3SPTpWs6aalb2GjMMprIdZL121UKNjR6k79jPrOQsQoRHHibcJVyDb0GH8laC00kRvrNVtK";
    private static final String SUCCESS_URL = "http://yourdomain.com/success?session_id={CHECKOUT_SESSION_ID}";
    private static final String CANCEL_URL = "http://yourdomain.com/cancel";

    public CommandeController() {
        this.commandeService = new commandeService();
        // Initialiser Stripe avec la clé secrète
        Stripe.apiKey = STRIPE_SECRET_KEY;
    }

    @FXML
    public void initialize() {
        WebEngine webEngine = mapView.getEngine();
        webEngine.setJavaScriptEnabled(true);
        webEngine.setUserAgent("NovenaHealth/1.0 (JavaFX WebView)");
        webEngine.load(getClass().getResource("/map.html").toExternalForm());

        webEngine.setOnError(event -> {
            System.out.println("WebView Error: " + event.getMessage());
        });

        webEngine.setOnAlert(event -> {
            String data = event.getData();
            if (data.startsWith("location:")) {
                String[] parts = data.substring(9).split(",", 3);
                try {
                    selectedLatitude = Double.parseDouble(parts[0]);
                    selectedLongitude = Double.parseDouble(parts[1]);
                    String encodedAddress = parts[2];
                    // Decode the URL-encoded address
                    String decodedAddress = URLDecoder.decode(encodedAddress, "UTF-8");
                    Platform.runLater(() -> {
                        adresseField.setText(decodedAddress);
                    });
                } catch (Exception e) {
                    Platform.runLater(() -> {
                        showAlert(Alert.AlertType.ERROR, "Erreur", "Erreur lors de la récupération des coordonnées: " + e.getMessage());
                    });
                }
            } else if (data.startsWith("debug:")) {
                System.out.println("Map Debug: " + data.substring(6));
            }
        });

        if (cartItems != null) {
            displayCartItems();
        }
    }

    public void setCartItems(Map<Offre, Integer> cartItems) {
        this.cartItems = cartItems;
        if (cartItems != null) {
            displayCartItems();
        }
    }

    private void displayCartItems() {
        cartItemsList.getChildren().clear();
        totalPrice = 0.0;

        HBox headerRow = new HBox(10);
        headerRow.getStyleClass().add("checkout-item-header");
        headerRow.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

        Label headerTitle = new Label("Offre");
        headerTitle.getStyleClass().add("checkout-header-label");
        headerTitle.setPrefWidth(150);

        Label headerQuantity = new Label("Qté");
        headerQuantity.getStyleClass().add("checkout-header-label");
        headerQuantity.setPrefWidth(60);

        Label headerPrice = new Label("Prix");
        headerPrice.getStyleClass().add("checkout-header-label");
        headerPrice.setPrefWidth(100);

        headerRow.getChildren().addAll(headerTitle, headerQuantity, headerPrice);
        cartItemsList.getChildren().add(headerRow);

        int index = 0;
        for (Map.Entry<Offre, Integer> entry : cartItems.entrySet()) {
            Offre offer = entry.getKey();
            int quantity = entry.getValue();
            HBox itemRow = new HBox(15);
            itemRow.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
            itemRow.getStyleClass().add("checkout-item-row");
            if (index % 2 == 0) {
                itemRow.getStyleClass().add("checkout-item-row-even");
            }

            Label titleLabel = new Label(offer.getTitre());
            titleLabel.getStyleClass().add("checkout-item-title");
            titleLabel.setPrefWidth(150);
            titleLabel.setWrapText(true);

            Label quantityLabel = new Label("x" + quantity);
            quantityLabel.getStyleClass().add("checkout-item-quantity");
            quantityLabel.setPrefWidth(60);

            double discountedPrice = calculateDiscountedPrice(offer);
            Label priceLabel = new Label(String.format("%.2f TND", discountedPrice));
            priceLabel.getStyleClass().add("checkout-item-price");
            priceLabel.setPrefWidth(100);

            itemRow.getChildren().addAll(titleLabel, quantityLabel, priceLabel);
            cartItemsList.getChildren().add(itemRow);

            totalPrice += discountedPrice * quantity;
            index++;
        }

        totalLabel.setText(String.format("Total: %.2f TND", totalPrice));
    }

    private double calculateDiscountedPrice(Offre offer) {
        if (offer.getPrix() >= 0 && offer.getRemise() >= 0) {
            double discount = offer.getPrix() * (offer.getRemise() / 100.0);
            return offer.getPrix() - discount;
        }
        return 0.0;
    }

    @FXML
    private void handleConfirmOrder() {
        try {
            String nom = nomField.getText().trim();
            String prenom = prenomField.getText().trim();
            String email = emailField.getText().trim();
            String adresse = adresseField.getText().trim();
            String remarques = remarquesArea.getText().trim();

            if (nom.isEmpty() || prenom.isEmpty() || email.isEmpty() || adresse.isEmpty()) {
                showAlert(Alert.AlertType.ERROR, "Erreur", "Veuillez remplir tous les champs obligatoires (Nom, Prénom, Email, Adresse).");
                return;
            }

            if (!email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
                showAlert(Alert.AlertType.ERROR, "Erreur", "Veuillez entrer une adresse email valide.");
                return;
            }

            if (selectedLatitude == 0.0 && selectedLongitude == 0.0) {
                showAlert(Alert.AlertType.ERROR, "Erreur", "Veuillez sélectionner une localisation sur la carte.");
                return;
            }

            commande newCommande = new commande();
            newCommande.setNom(nom);
            newCommande.setPrenom(prenom);
            newCommande.setAdresseMail(email);
            newCommande.setAdresseComplete(adresse);
            newCommande.setRemarques(remarques);
            newCommande.setLatitude(selectedLatitude);
            newCommande.setLongitude(selectedLongitude);
            newCommande.setMontantTotal(totalPrice);
            newCommande.setCreatedAt(LocalDateTime.now());
            newCommande.setQrCodePath("");

            // Créer une nouvelle commande
            commandeService.createCommande(newCommande, cartItems);

            // Créer une session de paiement Stripe
            String paymentUrl = createStripePaymentSession(newCommande);

            // Envoyer l'email de confirmation avec le lien de paiement
            sendConfirmationEmail(newCommande, email, nom, prenom, paymentUrl);

            showAlert(Alert.AlertType.INFORMATION, "Succès", "Commande enregistrée avec succès ! ID: " + newCommande.getId() + ". Un email de confirmation avec le PDF et le QR code a été envoyé.");

            // Vider le panier
            if (cartItems != null) {
                cartItems.clear();
            }

            // Fermer la fenêtre
            Stage stage = (Stage) confirmButton.getScene().getWindow();
            stage.close();

        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Erreur", "Erreur lors de l'enregistrement de la commande : " + e.getMessage());
            e.printStackTrace();
        }
    }

    private String createStripePaymentSession(commande commande) throws StripeException {
        // Taux de conversion TND vers USD (à mettre à jour régulièrement)
        double exchangeRate = 0.32; // 1 TND = 0.32 USD (exemple)

        // Convertir le montant en USD puis en centimes
        long amountInCents = (long) (commande.getMontantTotal() * exchangeRate * 100);

        // Créer les line items (articles) pour la session Stripe
        SessionCreateParams.Builder paramsBuilder = SessionCreateParams.builder()
                .setMode(SessionCreateParams.Mode.PAYMENT)
                .setSuccessUrl(SUCCESS_URL)
                .setCancelUrl(CANCEL_URL)
                .setCustomerEmail(commande.getAdresseMail());

        // Ajouter chaque article du panier
        for (Map.Entry<Offre, Integer> entry : cartItems.entrySet()) {
            Offre offer = entry.getKey();
            int quantity = entry.getValue();
            double discountedPrice = calculateDiscountedPrice(offer) * exchangeRate;
            long priceInCents = (long) (discountedPrice * 100);

            paramsBuilder.addLineItem(
                    SessionCreateParams.LineItem.builder()
                            .setQuantity((long) quantity)
                            .setPriceData(
                                    SessionCreateParams.LineItem.PriceData.builder()
                                            .setCurrency("usd")
                                            .setUnitAmount(priceInCents)
                                            .setProductData(
                                                    SessionCreateParams.LineItem.PriceData.ProductData.builder()
                                                            .setName(offer.getTitre())
                                                            .build())
                                            .build())
                            .build());
        }

        // Créer la session de paiement
        Session session = Session.create(paramsBuilder.build());

        return session.getUrl();
    }

    private String generateOrderPDF(commande commande, String nom, String prenom) throws Exception {
        String pdfPath = "order_" + commande.getId() + ".pdf";
        PdfWriter writer = new PdfWriter(pdfPath);
        PdfDocument pdf = new PdfDocument(writer);
        Document document = new Document(pdf);

        document.add(new Paragraph(new Text("Confirmation de Commande - Novena Health").setBold().setFontSize(16)));
        document.add(new Paragraph("ID de la commande : " + commande.getId()));
        document.add(new Paragraph("Client : " + prenom + " " + nom));
        document.add(new Paragraph("Date : " + commande.getCreatedAt()));
        document.add(new Paragraph("Adresse de livraison : " + commande.getAdresseComplete()));
        document.add(new Paragraph("Remarques : " + (commande.getRemarques().isEmpty() ? "Aucune" : commande.getRemarques())));
        document.add(new Paragraph("\nArticles commandés :"));

        for (Map.Entry<Offre, Integer> entry : cartItems.entrySet()) {
            Offre offer = entry.getKey();
            int quantity = entry.getValue();
            double discountedPrice = calculateDiscountedPrice(offer);
            document.add(new Paragraph("- " + offer.getTitre() + " (x" + quantity + ") : " + String.format("%.2f TND", discountedPrice * quantity)));
        }

        document.add(new Paragraph("\nMontant total : " + String.format("%.2f TND", commande.getMontantTotal())).setBold());
        document.close();
        return pdfPath;
    }

    private String generateQRCode(String paymentUrl, String commandeId) throws WriterException, java.io.IOException {
        String qrCodePath = "qrcode_" + commandeId + ".png";
        QRCodeWriter qrCodeWriter = new QRCodeWriter();
        BitMatrix bitMatrix = qrCodeWriter.encode(paymentUrl, BarcodeFormat.QR_CODE, 200, 200);
        MatrixToImageWriter.writeToPath(bitMatrix, "PNG", new File(qrCodePath).toPath());
        return qrCodePath;
    }

    private void sendConfirmationEmail(commande commande, String recipientEmail, String nom, String prenom, String paymentUrl) {
        final String senderEmail = "dhiaayadi25@gmail.com";
        final String senderPassword = "dgbujhjrrwonadnc";

        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");

        // Utilisation du nom complet pour la classe Session de JavaMail
        javax.mail.Session session = javax.mail.Session.getInstance(props, new javax.mail.Authenticator() {
            @Override
            protected javax.mail.PasswordAuthentication getPasswordAuthentication() {
                return new javax.mail.PasswordAuthentication(senderEmail, senderPassword);
            }
        });

        emailExecutor.submit(() -> {
            try {
                String pdfPath = generateOrderPDF(commande, nom, prenom);
                String qrCodePath = generateQRCode(paymentUrl, String.valueOf(commande.getId()));

                Message message = new MimeMessage(session);
                message.setFrom(new InternetAddress(senderEmail));
                message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(recipientEmail));
                message.setSubject("Confirmation de votre commande - Novena Health");

                StringBuilder emailContent = new StringBuilder();
                emailContent.append("Cher(e) ").append(prenom).append(" ").append(nom).append(",\n\n");
                emailContent.append("Merci pour votre commande chez Novena Health ! Voici les détails de votre commande :\n\n");
                emailContent.append("ID de la commande : ").append(commande.getId()).append("\n");
                emailContent.append("Date : ").append(commande.getCreatedAt()).append("\n");
                emailContent.append("Adresse de livraison : ").append(commande.getAdresseComplete()).append("\n");
                emailContent.append("Remarques : ").append(commande.getRemarques().isEmpty() ? "Aucune" : commande.getRemarques()).append("\n\n");
                emailContent.append("Articles commandés :\n");

                for (Map.Entry<Offre, Integer> entry : cartItems.entrySet()) {
                    Offre offer = entry.getKey();
                    int quantity = entry.getValue();
                    double discountedPrice = calculateDiscountedPrice(offer);
                    emailContent.append("- ").append(offer.getTitre()).append(" (x").append(quantity).append(") : ")
                            .append(String.format("%.2f TND", discountedPrice * quantity)).append("\n");
                }

                emailContent.append("\nMontant total : ").append(String.format("%.2f TND", commande.getMontantTotal())).append("\n\n");
                emailContent.append("Pour effectuer votre paiement, veuillez cliquer sur le lien suivant ou scanner le QR code ci-joint :\n");
                emailContent.append(paymentUrl).append("\n\n");
                emailContent.append("Vous trouverez en pièce jointe un PDF avec les détails de votre commande ainsi qu'un QR code pour le paiement.\n");
                emailContent.append("Nous vous contacterons bientôt pour toute mise à jour concernant votre commande.\n\n");

                MimeBodyPart textPart = new MimeBodyPart();
                textPart.setText(emailContent.toString());

                MimeBodyPart pdfPart = new MimeBodyPart();
                pdfPart.attachFile(pdfPath);

                MimeBodyPart qrCodePart = new MimeBodyPart();
                qrCodePart.attachFile(qrCodePath);

                Multipart multipart = new MimeMultipart();
                multipart.addBodyPart(textPart);
                multipart.addBodyPart(pdfPart);
                multipart.addBodyPart(qrCodePart);

                message.setContent(multipart);
                Transport.send(message);

                System.out.println("Email envoyé avec succès à : " + recipientEmail);

                // Supprimer les fichiers temporaires après envoi
                new File(pdfPath).delete();
                new File(qrCodePath).delete();
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Platform.runLater(() -> {
            Alert alert = new Alert(type);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        });
    }
}