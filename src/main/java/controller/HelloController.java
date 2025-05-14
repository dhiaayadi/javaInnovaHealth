package controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

public class HelloController implements Initializable {

    @FXML
    private Button btnCateg;

    @FXML
    private Button btnFormation;

    @FXML
    private Button btnInscrit;

    @FXML
    private AnchorPane view_pages;



    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

    }

    @FXML
    void switchForm(ActionEvent event) throws IOException {

        if(event.getSource()== btnFormation){
            Parent fxml= FXMLLoader.load(getClass().getResource("/gui/gestionFormation.fxml"));
            view_pages.getChildren().removeAll();
            view_pages.getChildren().setAll(fxml);
        }else if(event.getSource()==btnCateg){
            Parent fxml= FXMLLoader.load(getClass().getResource("/gui/gestionCategorie.fxml"));
            view_pages.getChildren().removeAll();
            view_pages.getChildren().setAll(fxml);
        }else if(event.getSource()==btnInscrit){
            Parent fxml= FXMLLoader.load(getClass().getResource("/gui/listFormationInscritBack.fxml"));
            view_pages.getChildren().removeAll();
            view_pages.getChildren().setAll(fxml);
        }

    }
}