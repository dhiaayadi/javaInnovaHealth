package Controllers;

import javafx.animation.FadeTransition;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import javafx.util.Duration;
import service.UtilisateurService;

import java.net.URL;
import java.util.ResourceBundle;

public class ResetPasswordController implements Initializable {
    @FXML private AnchorPane rootPane;

    @FXML
    private TextField codeField;

    @FXML
    private TextField newPasswordField;
    @FXML private ImageView logoImage;

    private String email; // Stocke l'e-mail de l'utilisateur
    private UtilisateurService utilisateurService = new UtilisateurService();
    @Override
    public void initialize(URL location, ResourceBundle resources) {

        rootPane.setPrefWidth(javafx.stage.Screen.getPrimary().getBounds().getWidth());
        rootPane.setPrefHeight(javafx.stage.Screen.getPrimary().getBounds().getHeight());
        // Animation de fade-in pour le logo
        rootPane.setPrefWidth(javafx.stage.Screen.getPrimary().getBounds().getWidth());
        rootPane.setPrefHeight(javafx.stage.Screen.getPrimary().getBounds().getHeight());
        FadeTransition fadeTransition = new FadeTransition(Duration.millis(2000), logoImage);
        fadeTransition.setFromValue(0.0);
        fadeTransition.setToValue(1.0);
        fadeTransition.setCycleCount(1);
        fadeTransition.setAutoReverse(false);
        fadeTransition.play();
    }

    public void setEmail(String email) {
        this.email = email;
    }
    private boolean isStrongPassword(String password) {
        // Vérifier la longueur minimale
        if (password.length() < 8) {
            return false;
        }

        // Vérifier les différents types de caractères
        boolean hasUppercase = false;
        boolean hasLowercase = false;
        boolean hasDigit = false;
        boolean hasSpecialChar = false;

        String specialChars = "!@#$%^&*()_+-=[]{}|;:,.<>?";

        for (char c : password.toCharArray()) {
            if (Character.isUpperCase(c)) {
                hasUppercase = true;
            } else if (Character.isLowerCase(c)) {
                hasLowercase = true;
            } else if (Character.isDigit(c)) {
                hasDigit = true;
            } else if (specialChars.indexOf(c) != -1) {
                hasSpecialChar = true;
            }
        }

        return hasUppercase && hasLowercase && hasDigit && hasSpecialChar;
    }

    @FXML
    private void handleResetPassword() {
        String code = codeField.getText().trim();
        String newPassword = newPasswordField.getText().trim();

        if (code.isEmpty() || newPassword.isEmpty()) {
            showAlert("Erreur", "Veuillez remplir tous les champs.");
            return;
        }
        // Vérifier la force du mot de passe
        if (!isStrongPassword(newPassword)) {
            showAlert("Erreur", "Le mot de passe doit contenir au moins 8 caractères, incluant une majuscule, une minuscule, un chiffre et un caractère spécial (!@#$%^&*()_+-=[]{}|;:,.<>?)");
            return;
        }

        // Vérifier le code
        if (utilisateurService.verifierCodeReinitialisation(email, code)) {
            // Mettre à jour le mot de passe
            if (utilisateurService.mettreAJourMotDePasse(email, newPassword)) {
                utilisateurService.marquerCodeCommeUtilise(email, code);
                showAlert("Succès", "Votre mot de passe a été réinitialisé !");
                handleBackToLogin();
            } else {
                showAlert("Erreur", "Échec de la mise à jour du mot de passe.");
            }
        } else {
            showAlert("Erreur", "Code invalide ou expiré.");
        }
    }
    @FXML
    private void handleBackToLogin() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/login.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) codeField.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Connexion");
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible de revenir à la connexion.");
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