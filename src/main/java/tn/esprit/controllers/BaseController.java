package tn.esprit.controllers;

import entities.Notification;
import entities.Notification;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import services.NotificationService;

import java.io.IOException;

public class BaseController {

    @FXML protected Button homeButton;
    @FXML protected Button btnRendezVous;
    @FXML protected Button formationButton;
    @FXML protected Button dossierMedicalButton;
    @FXML protected Button reclamationButton;
    @FXML protected Button btnInscription;
    @FXML protected Button userButton;
    @FXML protected VBox userMenu;
    @FXML protected Button notifyBtn;
    @FXML protected Label notificationBadge;
    @FXML protected VBox notificationMenu;
    @FXML protected ListView<Notification> notificationList;
    protected NotificationService notificationService;

    @FXML
    public void handleHomeAction(ActionEvent event) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/HomeFront.fxml"));
            Scene scene = new Scene(root);
            Stage stage = (Stage) homeButton.getScene().getWindow();
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void openRendezVous(ActionEvent event) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/DossierMedicale/AddDossierMedicale.fxml"));
            Scene scene = new Scene(root);
            Stage stage = (Stage) btnRendezVous.getScene().getWindow();
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void handleFormationButtonAction(ActionEvent event) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/gui/listFormationFront.fxml"));
            Scene scene = new Scene(root);
            Stage stage = (Stage) formationButton.getScene().getWindow();
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void handleReclamationButtonAction(ActionEvent event) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/Reclamation/IndexReclamation.fxml"));
            Scene scene = new Scene(root);
            Stage stage = (Stage) reclamationButton.getScene().getWindow();
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void handleDossierMedicalAction(ActionEvent event) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/DossierMedicale/indexDossierMedicale.fxml"));
            Scene scene = new Scene(root);
            Stage stage = (Stage) dossierMedicalButton.getScene().getWindow();
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    @FXML
    public void openmedical(ActionEvent event) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/DossierMedicale/indexDossierMedicale.fxml"));
            Scene scene = new Scene(root);
            Stage stage = (Stage) ((Button) event.getSource()).getScene().getWindow();
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    @FXML
    public void openreclamation(ActionEvent event) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/Reclamation/IndexReclamation.fxml"));
            Scene scene = new Scene(root);
            Stage stage = (Stage) ((Button) event.getSource()).getScene().getWindow();
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    @FXML
    public void handleInscriptionAction(ActionEvent event) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/gui/listFormationInscritFront.fxml"));
            Scene scene = new Scene(root);
            Stage stage = (Stage) ((Button) event.getSource()).getScene().getWindow();
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void handleUserButtonAction(ActionEvent event) {
        userMenu.setVisible(!userMenu.isVisible());
    }

    @FXML
    public void handleEditProfileAction(ActionEvent event) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/gui/UserProfile.fxml"));
            Scene scene = new Scene(root);
            Stage stage = (Stage) userButton.getScene().getWindow();
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void handleLogoutAction(ActionEvent event) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/gui/login.fxml"));
            Scene scene = new Scene(root);
            Stage stage = (Stage) userButton.getScene().getWindow();
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void handleServicesAction(ActionEvent event) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/FrontRendez.fxml"));
            Scene scene = new Scene(root);
            Stage stage = (Stage) ((Button) event.getSource()).getScene().getWindow();
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
} 