package controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.layout.AnchorPane;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

public class gestionFormationController implements Initializable {

    @FXML
    private Button btnAddFormation;

    @FXML
    private Button btnListFormation;

    @FXML
    private AnchorPane gestionFormationPane;



    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

    }

    @FXML
    void goToPages(ActionEvent event) throws IOException {
        if(event.getSource() == btnAddFormation) {
            Parent fxml = FXMLLoader.load(getClass().getResource("/gui/addFormation.fxml"));
            gestionFormationPane.getChildren().removeAll();
            gestionFormationPane.getChildren().setAll(fxml);
        } else if(event.getSource() == btnListFormation) {
            Parent fxml = FXMLLoader.load(getClass().getResource("/gui/listFormation.fxml"));
            gestionFormationPane.getChildren().removeAll();
            gestionFormationPane.getChildren().setAll(fxml);
        }
    }

}
