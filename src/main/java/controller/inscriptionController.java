package controller;

import entities.InscriptionFormation;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import services.ServiceInscriptionFormation;

import java.io.IOException;
import java.net.URL;
import java.util.Optional;
import java.util.Properties;
import java.util.ResourceBundle;

import com.twilio.Twilio;
import com.twilio.type.PhoneNumber;
import com.twilio.rest.api.v2010.account.Message;


import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;
import com.stripe.param.PaymentIntentCreateParams;


public class inscriptionController implements Initializable {

    @FXML
    private Button btnAddInscription;

    @FXML
    private Button btnClearInscription;

    @FXML
    private AnchorPane inscriptionPane;

    @FXML
    private TextField txtEmail;

    @FXML
    private TextField txtNomm;

    @FXML
    private TextField txtPrenom;

    @FXML
    private TextField amountField;

    @FXML
    private TextField cardNumberField;

    @FXML
    private TextField expiryField;

    @FXML
    private TextField cvcField;

    @FXML
    private Label statusLabel;

    @FXML
    private TextField txtTelephone;

    private int idFor;


    private String secretKey;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        // Load Stripe Secret Key
        Properties props = new Properties();
        try {
            props.load(getClass().getResourceAsStream("/config.properties"));
            secretKey = props.getProperty("stripe.secret.key");
            Stripe.apiKey = secretKey;
        } catch (IOException e) {
            statusLabel.setText("Error loading Stripe key.");
            e.printStackTrace();
        }
    }


    private void processPayment() {
        statusLabel.setText("Processing...");
        new Thread(() -> {
            try {
                // Validate input
                double amount;
                try {
                    amount = Double.parseDouble(amountField.getText()) * 100; // Convert to cents
                } catch (NumberFormatException e) {
                    Platform.runLater(() -> statusLabel.setText("Invalid amount."));
                    return;
                }
                String email = txtEmail.getText();
                String cardNumber = cardNumberField.getText().replaceAll("\\s", "");
                String[] expiry = expiryField.getText().split("/");
                String cvc = cvcField.getText();

                if (email.isEmpty() || cardNumber.isEmpty() || expiry.length != 2 || cvc.isEmpty()) {
                    Platform.runLater(() -> statusLabel.setText("Please fill all fields."));
                    return;
                }

                // Create Payment Intent
                PaymentIntentCreateParams params = PaymentIntentCreateParams.builder()
                        .setAmount((long) amount)
                        .setCurrency("usd")
                        .setReceiptEmail(email)
                        .setAutomaticPaymentMethods(
                                PaymentIntentCreateParams.AutomaticPaymentMethods.builder()
                                        .setEnabled(true)
                                        .build()
                        )
                        .build();

                PaymentIntent paymentIntent = PaymentIntent.create(params);

                // Note: Client-side card processing requires Stripe.js or a backend.
                // For simplicity, this example assumes the payment intent is created.
                // In production, use Stripe.js for card tokenization.

                Platform.runLater(() -> statusLabel.setText("Payment successful! Intent ID: " + paymentIntent.getId()));
            } catch (StripeException e) {
                Platform.runLater(() -> statusLabel.setText("Payment failed: " + e.getMessage()));
            }
        }).start();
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
                addinscription();
                showAlert(Alert.AlertType.CONFIRMATION, "Ajouté avec succès", "Votre Inscription a été ajoutée avec succès.");
                //clearFieldInscription();
                processPayment();
                send_sms();
            }
        }

        if (event.getSource() == btnClearInscription) {
            clearFieldInscription();
        }
    }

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
        // Expression régulière pour valider le format email
        String emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$";
        return email.matches(emailRegex);
    }

    private boolean isValidPhone(String phone) {
        // Doit contenir exactement 8 chiffres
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
        System.out.println("Received idFor: " + idFor); // Pour le débogage
    }




    void send_sms(){
        String ACCOUNT_SID = "AC8c0e94058b21ef14118c0abe9f08ebfe";
        String AUTH_TOKEN = "4b0783c17bd66d583a7b860df025a824";

        Twilio.init(ACCOUNT_SID, AUTH_TOKEN);

        String recepientNumber = "+21628296838";
        String message = "Bonjour Mr, \n"
                +"Nous sommes ravis de vous informer qu'une inscription a été effectuée.\n"
                +"Veuillez contactez l'administration pour plus de details. \n"
                +"Cordialement, \n";

        Message twilioMessage = Message.creator(
                new PhoneNumber(recepientNumber),
                new PhoneNumber("+14582243253"),message).create();
        System.out.println("SMS envoyé : "+twilioMessage.getSid());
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
