package controller;

import entities.Service;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.File;

public class ServiceDetailsController {

    @FXML
    private ImageView detailImage;

    @FXML
    private Label detailName;

    @FXML
    private Label detailCategorie;

    @FXML
    private Label detailPrix;

    @FXML
    private Label detailDuree;

    @FXML
    private Label detailDomicile;

    @FXML
    private Label detailContent;

    @FXML
    private Button closeBtn;

    @FXML
    private Button reserveBtn;

    private Service service;


    public void setService(Service service) {
        this.service = service;

        detailName.setText(service.getNom());
        detailCategorie.setText("Catégorie: " + service.getCategorie());
        detailPrix.setText("Prix: " + service.getPrix() + " TND");
        detailDuree.setText("Durée: " + service.getDuree() + " minutes");
        detailDomicile.setText("À domicile: " + (service.isDispoDomicile() ? "Oui" : "Non"));
        detailContent.setText(service.getContent());

        // Bold only the label names
        detailCategorie.setStyle("-fx-font-weight: bold; -fx-text-fill: #4a4a4a;");
        detailPrix.setStyle("-fx-font-weight: bold; -fx-text-fill: #4a4a4a;");
        detailDuree.setStyle("-fx-font-weight: bold; -fx-text-fill: #4a4a4a;");
        detailDomicile.setStyle("-fx-font-weight: bold; -fx-text-fill: #4a4a4a;");

        try {
            File file = new File(service.getImage());
            if (file.exists()) {
                detailImage.setImage(new Image(file.toURI().toString()));
            } else {
                detailImage.setImage(new Image(getClass().getResource("/default.png").toExternalForm()));
            }
        } catch (Exception e) {
            detailImage.setImage(new Image(getClass().getResource("/default.png").toExternalForm()));
        }
    }

    @FXML
    private void onClose() {
        Stage stage = (Stage) closeBtn.getScene().getWindow();
        stage.close();
    }

    @FXML
    private void onReserve() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/FormRendezVous.fxml"));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("Réserver un Rendez-vous");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(new Scene(root));
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
