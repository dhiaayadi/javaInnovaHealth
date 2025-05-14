package controller;

import entities.Formation;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;
import services.ServiceCategorie;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.util.ResourceBundle;

public class listFormationFrontCardController implements Initializable {
    @FXML
    private Label labelDateDebut;

    @FXML
    private ImageView labelImg;

    @FXML
    private Label labelLieu;

    @FXML
    private Label labelPrix;

    @FXML
    private Label labelTitre;

    private static int id;

    public int getId(){
        return this.id;
    }

    ServiceCategorie sc = new ServiceCategorie();

    Formation form;
    public void setData (Formation form){
        this.form = form;
        labelTitre.setText(form.getTitre());
        labelDateDebut.setText(String.valueOf(form.getDate_debut()));
        labelLieu.setText(form.getLieu());
        labelPrix.setText(String.valueOf(form.getPrix()));
        labelImg.setImage(new Image("file:/Users/elatebourbi/Desktop/projetpi_gestionformation 2/src/main/java/uploads/"+form.getImage()));
        this.id=form.getId();
    }


    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

    }


    @FXML
    void open_ajouterInscription(ActionEvent event) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/gui/inscription.fxml"));
        Parent fxml = loader.load();

        // Get the controller of the next page
        inscriptionController controller = loader.getController();

        // Pass the id of the formation
        controller.setIdFor(this.getId());

        Stage stage = new Stage();
        stage.setTitle("Add Inscription | Formation : " + this.getId());
        stage.setScene(new Scene(fxml));
        stage.showAndWait();
    }
}
