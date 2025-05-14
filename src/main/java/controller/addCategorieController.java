package controller;

import entities.Categorie;
import entities.Formation;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import services.ServiceCategorie;
import services.ServiceFormation;

import java.net.URL;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.Optional;
import java.util.ResourceBundle;

public class addCategorieController implements Initializable {

    @FXML
    private AnchorPane addCategoriePane;

    @FXML
    private Button btnAddCategorie;

    @FXML
    private Button btnClearCategorie;

    @FXML
    private TextArea txtDescription;

    @FXML
    private TextField txtTitre;

    @FXML
    void AjoutCategorie(ActionEvent event) {
        //check if not empty
        if(event.getSource() == btnAddCategorie){
            if (txtTitre.getText().isEmpty() || txtDescription.getText().isEmpty())
            {
                Alert alert = new Alert(Alert.AlertType.WARNING);
                alert.setTitle("Information manquante");
                alert.setHeaderText(null);
                alert.setContentText("Vous devez remplir tous les détails concernant votre Categorie.");
                Optional<ButtonType> option = alert.showAndWait();

            } else {
                addCategorie();
                Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
                alert.setTitle("Ajouté avec succès");
                alert.setHeaderText(null);
                alert.setContentText("Votre Categorie a été ajoutée avec succès.");
                Optional<ButtonType> option = alert.showAndWait();

                clearFieldCategorie();
            }
        }
        if(event.getSource() == btnClearCategorie){
            clearFieldCategorie();
        }
    }

    @FXML
    void clearFieldCategorie() {
        txtTitre.clear();
        txtDescription.clear();
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

    }

    private void addCategorie() {
        // From Formulaire
        String titre = txtTitre.getText();
        String description = txtDescription.getText();

        Categorie categ = new Categorie(
                titre, description);
        ServiceCategorie sc = new ServiceCategorie();
        sc.ajouter(categ);
    }
}
