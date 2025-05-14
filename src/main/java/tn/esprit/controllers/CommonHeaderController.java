package tn.esprit.controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import tn.esprit.utils.NavigationUtil;
import java.io.IOException;

public class CommonHeaderController {
    @FXML private Label userLabel;

    @FXML
    public void initialize() {
        userLabel.setText("Utilisateur");
    }
    private Stage stage;

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    @FXML
    private void goToDossiers() throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource("/DossierMedicale/indexDossierMedicale.fxml"));
        Stage currentStage = (Stage) userLabel.getScene().getWindow();
        currentStage.setScene(new Scene(root));
        currentStage.setTitle("Dossiers Médicaux");
    }
    @FXML
    private void goToReclamations() throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource("/Reclamation/IndexReclamation.fxml"));
        Stage currentStage = (Stage) userLabel.getScene().getWindow();
        currentStage.setScene(new Scene(root));
        currentStage.setTitle("Dossiers Médicaux");
    }


}