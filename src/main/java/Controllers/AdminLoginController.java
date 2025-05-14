package Controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import service.UtilisateurService;

public class AdminLoginController {
    @FXML private AnchorPane rootPane;

    @FXML
    private TextField adminEmail;

    @FXML
    private TextField adminPassword;

    private UtilisateurService utilisateurService = new UtilisateurService();
    public void initialize()
    {
        rootPane.setPrefWidth(javafx.stage.Screen.getPrimary().getBounds().getWidth());
        rootPane.setPrefHeight(javafx.stage.Screen.getPrimary().getBounds().getHeight());
    }

    @FXML
    private void handleAdminLogin() {
        String email = adminEmail.getText().trim();
        String password = adminPassword.getText().trim();

        if (email.isEmpty() || password.isEmpty()) {
            showAlert("Erreur", "Veuillez remplir tous les champs.");
            return;
        }

        // Vérifier si l'utilisateur est un admin et si les identifiants sont corrects
        String userType = utilisateurService.getUserType(email);
        if (userType == null) {
            showAlert("Erreur", "Utilisateur non trouvé.");
            return;
        }

        if (!userType.equals("admin")) {
            showAlert("Erreur", "Accès refusé : vous n'êtes pas un administrateur.");
            return;
        }

        if (utilisateurService.login(email, password)!=null) {
            try {
                // Rediriger vers la page du back-office
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/admin_dashboard.fxml"));
                Parent root = loader.load();
                Stage stage = (Stage) adminEmail.getScene().getWindow();
                stage.setScene(new Scene(root));
                stage.setTitle("Back-office Administrateur");
            } catch (Exception e) {
                e.printStackTrace();
                showAlert("Erreur", "Impossible de charger le back-office.");
            }
        } else {
            showAlert("Erreur", "Email ou mot de passe incorrect.");
        }
    }

    @FXML
    private void handleBackToLogin() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/login.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) adminEmail.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Connexion");
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible de revenir à la page de connexion.");
        }
    }

    private void showAlert(String titre, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titre);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}