package controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class DashboardController {

    private Stage primaryStage;

    public void setPrimaryStage(Stage primaryStage) {
        this.primaryStage = primaryStage;
    }

    @FXML
    private void afficherOffres() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/offre.fxml"));
            Parent root = loader.load();

            OffreController controller = loader.getController();
            controller.setPrimaryStage(primaryStage); // Utilisez le même primaryStage

            // Ne créez pas une nouvelle scène, réutilisez celle existante
            primaryStage.getScene().setRoot(root);
            primaryStage.setTitle("Gestion des Offres");

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible d'ouvrir la gestion des offres");
        }
    }

    @FXML
    private void gererSponsors() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/ajouter_sponsor.fxml"));
            Parent root = loader.load();

            AjouterSponsorController controller = loader.getController();

            // Créez une nouvelle fenêtre modale pour les sponsors
            Stage sponsorStage = new Stage();
            controller.setStage(sponsorStage);

            sponsorStage.setScene(new Scene(root));
            sponsorStage.setTitle("Gestion des Sponsors");
            sponsorStage.initModality(Modality.WINDOW_MODAL);
            sponsorStage.initOwner(primaryStage);
            sponsorStage.showAndWait();

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible d'ouvrir la gestion des sponsors");
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
