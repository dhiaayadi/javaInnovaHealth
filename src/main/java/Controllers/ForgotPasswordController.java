package Controllers;

import javafx.animation.FadeTransition;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import javafx.util.Duration;
import service.EmailService;
import service.UtilisateurService;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

public class ForgotPasswordController implements Initializable {
    @FXML private AnchorPane rootPane;

    @FXML
    private TextField txtEmail;
    @FXML
    private Hyperlink loginLink;
    @FXML private ImageView logoImage;

    private UtilisateurService utilisateurService = new UtilisateurService();
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        rootPane.setPrefWidth(javafx.stage.Screen.getPrimary().getBounds().getWidth());
        rootPane.setPrefHeight(javafx.stage.Screen.getPrimary().getBounds().getHeight());
        // Animation de fade-in pour le logo
        FadeTransition fadeTransition = new FadeTransition(Duration.millis(2000), logoImage);
        fadeTransition.setFromValue(0.0);
        fadeTransition.setToValue(1.0);
        fadeTransition.setCycleCount(1);
        fadeTransition.setAutoReverse(false);
        fadeTransition.play();
    }

    @FXML
    private void handleSendEmail() {
        String email = txtEmail.getText();

        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            showAlert("Erreur", "Adresse email invalide.");
            return;
        }

        if (!utilisateurService.emailExiste(email)) {
            showAlert("Erreur", "Aucun compte n'est associé à cet email.");
            return;
        }

        // Générer un code de réinitialisation
        String code = utilisateurService.genererCodeReinitialisation(email);
        if (code == null) {
            showAlert("Erreur", "Échec de la génération du code de réinitialisation.");
            return;
        }

        // Envoyer le code par e-mail
        boolean emailEnvoye = EmailService.envoyerEmail(
                email,
                "Réinitialisation de mot de passe",
                "Utilisez ce code pour réinitialiser votre mot de passe : " + code +
                        "\nCe code est valide pendant 15 minutes."
        );

        if (emailEnvoye) {
            showAlert("Succès", "Un code de réinitialisation a été envoyé à votre e-mail !");
            // Rediriger vers la fenêtre de saisie du code
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/reset-password-view.fxml"));
                Parent root = loader.load();
                ResetPasswordController controller = loader.getController();
                controller.setEmail(email); // Passer l'e-mail au nouveau contrôleur
                Stage stage = (Stage) txtEmail.getScene().getWindow();
                stage.setScene(new Scene(root));
                stage.setTitle("Saisir le code de réinitialisation");
            } catch (Exception e) {
                e.printStackTrace();
                showAlert("Erreur", "Impossible de charger la fenêtre de réinitialisation.");
            }
        } else {
            showAlert("Erreur", "Échec de l'envoi de l'email.");
        }
    }
    @FXML
    private void returnToLogin() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/login.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) loginLink.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Connexion");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void showAlert(String titre, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titre);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
