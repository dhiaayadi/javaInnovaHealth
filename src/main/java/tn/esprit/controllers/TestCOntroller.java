package tn.esprit.controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.input.KeyCombination;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import tn.esprit.services.ReclamationService;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

public class TestCOntroller implements Initializable {
    @FXML
    private Text liste;


    //new instance for class service
    ReclamationService reclamationService = new ReclamationService() ;


    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

       liste.setText(reclamationService.getAll().toString());

    }


    @FXML
    void navigationtoindex(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Reclamation/IndexReclamation.fxml"));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("index");
            stage.setScene(new Scene(root));
            // Set to full screen
            stage.setFullScreen(true);
            stage.setFullScreenExitHint("Press ESC to exit full screen");
            stage.setFullScreenExitKeyCombination(KeyCombination.NO_MATCH);
            stage.showAndWait();

        } catch (IOException e) {
        }
    }














}
