package controller;

import entities.InscriptionFormation;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import services.ServiceFormation;
import services.ServiceInscriptionFormation;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;

public class updateInscritFrontController implements Initializable {


    @FXML
    private Button btnClearInscription;

    @FXML
    private Button btnupdateinscription;

    @FXML
    private TextField txtEmail;

    @FXML
    private TextField txtNomm;

    @FXML
    private TextField txtPrenom;

    @FXML
    private TextField txtTelephone;

    @FXML
    private AnchorPane updateInscritFrontPane;


    InscriptionFormation inscritf;
    private int idInscFor;

    public void setIdInscFor(int idInscFor) {
        this.idInscFor = idInscFor;
        System.out.println("Received idInscFor: " + idInscFor); // Debugging purpose
    }

    int idFormation=0;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        FXMLLoader fxmlLoader = new FXMLLoader();
        fxmlLoader.setLocation(getClass().getResource("/gui/itemInscritFront.fxml"));
        try {
            AnchorPane anchorPane = fxmlLoader.load();
            HBox hBox = (HBox) anchorPane.getChildren().get(0);
            itemInscritFrontController item = fxmlLoader.getController();
            ServiceInscriptionFormation sif = new ServiceInscriptionFormation();
            inscritf = sif.getById(item.getId());
            this.idInscFor = inscritf.getId();
            idFormation = inscritf.getFormation_id();
            txtNomm.setText(inscritf.getNom());
            txtPrenom.setText(inscritf.getPrenom());
            txtEmail.setText(inscritf.getEmail());
            txtTelephone.setText(inscritf.getTelephone());

        } catch (IOException ex) {
            Logger.getLogger(itemInscritFrontController.class.getName()).log(Level.SEVERE, null, ex);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }


    @FXML
    void UpdateInscription(ActionEvent event) {
        //check if not empty
        if(event.getSource() == btnupdateinscription){
            if (txtNomm.getText().isEmpty() || txtPrenom.getText().isEmpty()
                    || txtEmail.getText().isEmpty() || txtTelephone.getText().isEmpty()
                    || idFormation == 0)
            {
                Alert alert = new Alert(Alert.AlertType.WARNING);
                alert.setTitle("Information manquante");
                alert.setHeaderText(null);
                alert.setContentText("Vous devez remplir tous les détails concernant votre Inscription.");
                Optional<ButtonType> option = alert.showAndWait();

            } else {
                modifierInscription();
                Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
                alert.setTitle("Modifiée avec succès");
                alert.setHeaderText(null);
                alert.setContentText("Votre Inscription a été modifiée avec succès.");
                Optional<ButtonType> option = alert.showAndWait();
            }
        }
        if(event.getSource() == btnClearInscription){
            clearFieldInscription();
        }
    }

    @FXML
    void clearFieldInscription() {
        txtNomm.clear();
        txtPrenom.clear();
        txtEmail.clear();
        txtTelephone.clear();
    }


    private void modifierInscription() {
        // From Formulaire
        String nom = txtNomm.getText();
        String prenom = txtPrenom.getText();
        String email = txtEmail.getText();
        String telephone = txtTelephone.getText();

        InscriptionFormation i = new InscriptionFormation (
                this.idInscFor,
                inscritf.getFormation_id(),nom,prenom,email,telephone);

        ServiceInscriptionFormation si = new ServiceInscriptionFormation();
        si.modifier(i);
    }

}

