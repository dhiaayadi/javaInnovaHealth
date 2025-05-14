package controller;

import entities.Formation;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import services.ServiceCategorie;
import services.ServiceFormation;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.util.Optional;
import java.util.ResourceBundle;

public class itemFormationController implements Initializable {

    @FXML
    private Button btnModifierFormation;

    @FXML
    private Button btnSupprimerFormation;

    @FXML
    private ImageView imgFormation;

    @FXML
    private AnchorPane itemFormationPane;

    @FXML
    private Label labelCateg;

    @FXML
    private Label labelDateDebut;

    @FXML
    private Label labelPrix;

    @FXML
    private Label labelDateFin;

    @FXML
    private Label labelLieu;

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

        try {
            labelCateg.setText(sc.getById(form.getCategorie_id()).getNom());
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        labelTitre.setText(form.getTitre());
        labelDateDebut.setText(String.valueOf(form.getDate_debut()));
        labelDateFin.setText(String.valueOf(form.getDate_fin()));
        labelLieu.setText(form.getLieu());
        labelPrix.setText(String.valueOf(form.getPrix()));
        imgFormation.setImage(new Image("file:/Users/elatebourbi/Desktop/projetpi_gestionformation 2/src/main/java/uploads/"+form.getImage()));
        this.id=form.getId();
    }



    @FXML
    void open_UpdateFormation(ActionEvent event) throws IOException {
        Parent fxml= FXMLLoader.load(getClass().getResource("/gui/updateFormation.fxml"));
        Stage stage = new Stage();
        stage.setTitle("Update Formation");
        stage.setScene(new Scene(fxml));
        stage.showAndWait();
    }

    @FXML
    void supprimerFormation(ActionEvent event) throws SQLException {
        ServiceFormation sf = new ServiceFormation();

        // Afficher une boîte de dialogue de confirmation
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmation");
        alert.setHeaderText("Voulez-vous vraiment supprimer cette Formation ?");
        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            // Récupérer l'ID de la formation sélectionnée
            int id = this.form.getId();

            // Supprimer la formation de la base de données
            sf.supprimer(id);
        }
    }



    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

    }
}
