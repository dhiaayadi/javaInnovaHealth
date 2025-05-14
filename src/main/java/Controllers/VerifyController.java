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

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

public class VerifyController implements Initializable {
    @FXML private AnchorPane rootPane;
    @FXML private TextField emailField;
    @FXML private TextField codeField;
    @FXML private ImageView logoImage;

    private final UtilisateurService utilisateurService = new UtilisateurService();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        rootPane.setPrefWidth(javafx.stage.Screen.getPrimary().getBounds().getWidth());
        rootPane.setPrefHeight(javafx.stage.Screen.getPrimary().getBounds().getHeight());
        FadeTransition fadeTransition = new FadeTransition(Duration.millis(2000), logoImage);
        fadeTransition.setFromValue(0.0);
        fadeTransition.setToValue(1.0);
        fadeTransition.setCycleCount(1);
        fadeTransition.setAutoReverse(false);
        fadeTransition.play();
    }

    @FXML
    private void verifyAccount() {
        String email = emailField.getText().trim();
        String code = codeField.getText().trim();

        if (email.isEmpty() || code.isEmpty()) {
            showAlert("Erreur", "Veuillez remplir tous les champs.");
            return;
        }

        boolean verified = utilisateurService.verifyUser(email, code);
        if (verified) {
            showAlert("Succès", "Votre compte a été vérifié avec succès ! Veuillez maintenant enregistrer votre visage pour la reconnaissance faciale.");
            goToFaceCapture();
        } else {
            showAlert("Erreur", "Échec de la vérification. Vérifiez votre email et votre code.");
        }
    }

    private void goToFaceCapture() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/face_capture.fxml"));
            Parent root = loader.load();
            FaceCaptureController controller = loader.getController();
            String email = emailField.getText().trim(); // Assure-toi que emailField est le champ où l'utilisateur entre son email
            controller.setEmail(email); // Appelle setEmail avec l'email
            Stage stage = (Stage) emailField.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Capture Faciale");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible de charger la page de capture faciale.");
        }
    }

    @FXML
    private void goToLogin() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/login.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) emailField.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Connexion");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible de charger la page de connexion.");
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