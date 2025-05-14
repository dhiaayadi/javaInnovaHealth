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


public class gestionCategorieController implements Initializable {

    @FXML
    private Button btnAddCategorie;

    @FXML
    private Button btnListCategorie;

    @FXML
    private AnchorPane gestionCategoriePane;


    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

    }

    @FXML
    void goToPages(ActionEvent event) throws IOException {
        if(event.getSource()== btnAddCategorie){
            Parent fxml= FXMLLoader.load(getClass().getResource("/gui/addCategorie.fxml"));
            gestionCategoriePane.getChildren().removeAll();
            gestionCategoriePane.getChildren().setAll(fxml);
        }else if(event.getSource()==btnListCategorie){
            Parent fxml= FXMLLoader.load(getClass().getResource("/gui/listCategorie.fxml"));
            gestionCategoriePane.getChildren().removeAll();
            gestionCategoriePane.getChildren().setAll(fxml);
        }
    }
}
