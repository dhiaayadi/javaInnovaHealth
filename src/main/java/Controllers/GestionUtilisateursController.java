package Controllers;

import entite.Utilisateur;
import javafx.animation.FadeTransition;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.util.Duration;
import service.UtilisateurService;
import util.SessionManager;

import java.io.IOException;
import java.time.LocalDateTime;

public class GestionUtilisateursController {
    @FXML private AnchorPane rootPane;
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private TextField nomField;
    @FXML private TextField prenomField;
    @FXML private TextField ageField;
    @FXML private ComboBox<String> typeCombo;
    @FXML private TextField numeroTelephoneField;
    @FXML private Button dashboardBtn;
    @FXML private Button utilisateursBtn;
    @FXML private VBox navButtonsContainer;
    private boolean navVisible = true;


    private UtilisateurService utilisateurService = new UtilisateurService();

    @FXML
    private void initialize() {
        toggleNavigation();
        rootPane.setPrefWidth(Screen.getPrimary().getBounds().getWidth());
        rootPane.setPrefHeight(Screen.getPrimary().getBounds().getHeight());

        // Vérifier que les champs FXML sont bien injectés
        System.out.println("emailField : " + (emailField != null ? "OK" : "NULL"));
    }

    @FXML
    private void ajouterUtilisateur() {
        String email = emailField.getText().trim();
        String password = passwordField.getText().trim();
        String nom = nomField.getText().trim();
        String prenom = prenomField.getText().trim();
        String ageText = ageField.getText().trim();
        String type = typeCombo.getValue();
        String numeroTelephone = numeroTelephoneField.getText().trim();
        LocalDateTime created_at = null;
        boolean is_verified = true;
        boolean is_blocked = false;
        boolean is_active = true;
        boolean is_approved = true;

        if (email.isEmpty() || password.isEmpty() || nom.isEmpty() || prenom.isEmpty() || ageText.isEmpty() || type == null || numeroTelephone.isEmpty()) {
            showAlert("Erreur", "Veuillez remplir tous les champs.");
            return;
        }

        int age;
        try {
            age = Integer.parseInt(ageText);
            if (age <= 0) {
                showAlert("Erreur", "L'âge doit être un nombre positif.");
                return;
            }
        } catch (NumberFormatException e) {
            showAlert("Erreur", "L'âge doit être un nombre entier valide.");
            return;
        }

        if (!isEmailValid(email)) {
            showAlert("Email invalide", "Veuillez entrer une adresse email valide.");
            return;
        }
        if (!isPhoneValid(numeroTelephone)) {
            showAlert("Numéro de téléphone invalide", "Le numéro doit contenir exactement 8 chiffres.");
            return;
        }

        boolean success = utilisateurService.insererUtilisateur(email, password, nom, prenom, age, type, numeroTelephone, created_at, is_verified, is_blocked, is_active, is_approved);

        if (success) {
            showAlert("Succès", "Utilisateur ajouté avec succès !");
            reinitialiserFormulaire();
        } else {
            showAlert("Erreur", "Échec de l'ajout de l'utilisateur. L'email existe peut-être déjà.");
        }
    }

    @FXML
    private void reinitialiserFormulaire() {
        emailField.clear();
        passwordField.clear();
        nomField.clear();
        prenomField.clear();
        ageField.clear();
        typeCombo.setValue(null);
        numeroTelephoneField.clear();
    }

    @FXML
    private void openListeUtilisateurs() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/liste_utilisateurs.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) emailField.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Liste des Utilisateurs");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible d'ouvrir la liste des utilisateurs.");
        }
    }

    @FXML
    private void returnToDashboard() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/admin_dashboard.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) dashboardBtn.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Back-office Administrateur");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible de retourner au tableau de bord.");
        }
    }

    @FXML
    public void handleLogout() {
        SessionManager.clearSession();

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/login.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) dashboardBtn.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Connexion");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible de retourner à la page de connexion.");
        }
    }

    private boolean isEmailValid(String email) {
        return email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");
    }

    private boolean isPhoneValid(String phone) {
        return phone.matches("^\\d{8}$");
    }
    @FXML
    private void toggleNavigation() {
        navVisible = !navVisible;

        FadeTransition fade = new FadeTransition(Duration.millis(300), navButtonsContainer);
        fade.setFromValue(navVisible ? 0 : 1);
        fade.setToValue(navVisible ? 1 : 0);

        navButtonsContainer.setDisable(!navVisible);
        fade.play();
    }

    private void showAlert(String titre, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titre);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}