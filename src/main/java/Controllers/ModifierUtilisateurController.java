package Controllers;

import entite.Utilisateur;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import service.UtilisateurService;
import util.SessionManager;

import java.io.IOException;

public class ModifierUtilisateurController {
    @FXML private AnchorPane rootPane;




    @FXML
    private TextField emailField;
    private boolean isEmailValid(String email) {
        return email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");
    }

    @FXML
    private TextField nomField;

    @FXML
    private TextField prenomField;

    @FXML
    private TextField ageField;

    @FXML
    private ComboBox<String> typeCombo;

    @FXML
    private TextField numeroTelephoneField;
    private boolean isPhoneValid(String phone) {
        return phone.matches("^\\d{8}$");
    }

    @FXML
    private Button dashboardBtn;

    @FXML
    private Button utilisateursBtn;

    private UtilisateurService utilisateurService = new UtilisateurService();
    private Utilisateur utilisateur; // Utilisateur à modifier

    // Méthode pour initialiser l'utilisateur à modifier
    public void setUtilisateur(Utilisateur utilisateur) {
        this.utilisateur = utilisateur;
        // Pré-remplir le formulaire avec les données de l'utilisateur
        emailField.setText(utilisateur.getEmail());
        nomField.setText(utilisateur.getNom());
        prenomField.setText(utilisateur.getPrenom());
        ageField.setText(String.valueOf(utilisateur.getAge()));
        typeCombo.setValue(utilisateur.getType());
        numeroTelephoneField.setText(utilisateur.getNumeroTelephone());
    }

    @FXML
    private void initialize() {
        // Afficher le message de bienvenue
        rootPane.setPrefWidth(javafx.stage.Screen.getPrimary().getBounds().getWidth());
        rootPane.setPrefHeight(javafx.stage.Screen.getPrimary().getBounds().getHeight());
    }

    @FXML
    private void modifierUtilisateur() {
        String email = emailField.getText().trim();
        String nom = nomField.getText().trim();
        String prenom = prenomField.getText().trim();
        String ageText = ageField.getText().trim();
        String type = typeCombo.getValue();
        String numeroTelephone = numeroTelephoneField.getText().trim();


        // Validation des champs
        if (email.isEmpty() || nom.isEmpty() || prenom.isEmpty() || ageText.isEmpty() || type == null || numeroTelephone.isEmpty()) {
            showAlert("Erreur", "Veuillez remplir tous les champs.");
            return;
        }

        // Valider que l'âge est un entier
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

        if (!isPhoneValid(numeroTelephone)) {
            showAlert("Numéro de téléphone invalide", "Le numéro doit contenir exactement 8 chiffres.");
            return;
        }
        if (!isEmailValid(email)) {
            showAlert("Email invalide", "Veuillez entrer une adresse email valide.");
            return;
        }

        // Mettre à jour l'utilisateur
        utilisateur.setEmail(email);
        utilisateur.setNom(nom);
        utilisateur.setPrenom(prenom);
        utilisateur.setAge(age);
        utilisateur.setType(type);
        utilisateur.setNumeroTelephone(numeroTelephone);


        boolean success = utilisateurService.modifierUtilisateur(utilisateur);
        if (success) {
            showAlert("Succès", "Utilisateur modifié avec succès !");
            returnToGestionUtilisateurs();
        } else {
            showAlert("Erreur", "Échec de la modification de l'utilisateur. Vérifiez les données.");
        }
    }

    @FXML
    private void returnToGestionUtilisateurs() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/gestion_utilisateurs.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) emailField.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Gestion des Utilisateurs");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible de retourner à la gestion des utilisateurs.");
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
        // Supprimer la session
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

    private void showAlert(String titre, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titre);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}