package tn.esprit.controllers;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import java.io.IOException;

public class homeFrontController {

    @FXML private Button offresButton;
    @FXML private Button rendezVousButton;
    @FXML private Button gestionReclmationButton;
    @FXML private Button userButton;
    @FXML private VBox userMenu;
    @FXML private Button editProfileButton;
    @FXML private Button logoutButton;

    @FXML
    public void initialize() {
        userMenu.setVisible(false);
    }

    @FXML
    private void handleOffresButtonAction() {
        loadView("/ListOffres.fxml");
    }

    @FXML
    private void handleRendezVousButtonAction() {
        System.out.println("Rendez_Vous cliqué");
        // loadView("/RendezVous.fxml");
    }

    @FXML
    private void handleGestionSuiviButtonAction() {
        System.out.println("Gestion de reclamation cliqué");
         loadView("/Reclamation/AddReclamation.fxml");
    }

    @FXML
    private void handleUserButtonAction() {
        userMenu.setVisible(!userMenu.isVisible());
    }

    @FXML
    private void handleEditProfileAction() {
        System.out.println("Modifier profil cliqué");
        // loadView("/EditProfile.fxml");
    }

    @FXML
    private void handleLogoutAction() {
        System.out.println("Déconnexion cliquée");
        // loadView("/Login.fxml");
    }

    private void loadView(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();
            Stage stage = (Stage) offresButton.getScene().getWindow();
            Scene scene = new Scene(root, 1233, 760);
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Error loading FXML file: " + fxmlPath);
        }
    }
}