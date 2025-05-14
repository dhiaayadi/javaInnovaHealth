package controller;

import entities.InscriptionFormation;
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
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import services.ServiceFormation;
import services.ServiceInscriptionFormation;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.util.Optional;
import java.util.ResourceBundle;

public class itemInscritFrontController implements Initializable {

    @FXML
    private Button btnUpdateInscrit;

    @FXML
    private Button btnSupprimerInscrit;

    @FXML
    private AnchorPane itemInscritFrontPane;

    @FXML
    private Label labelEmail;

    @FXML
    private Label labelNom;

    @FXML
    private Label labelFormation;

    @FXML
    private Label labelPrenom;

    @FXML
    private Label labelTelephone;

    private static int id;

    public int getId(){
        return this.id;
    }


    ServiceFormation sf = new ServiceFormation();
    InscriptionFormation ins;
    public void setData (InscriptionFormation ins){
        this.ins = ins;
        labelNom.setText(ins.getNom());
        labelPrenom.setText(ins.getPrenom());
        labelEmail.setText(ins.getEmail());
        labelTelephone.setText(ins.getTelephone());
        try {
            labelFormation.setText(sf.getById(ins.getFormation_id()).getTitre());
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        this.id=ins.getId();
    }



    @FXML
    void supprimerInscrit(ActionEvent event) throws SQLException {
        ServiceInscriptionFormation sif = new ServiceInscriptionFormation();

        // Afficher une boîte de dialogue de confirmation
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmation");
        alert.setHeaderText("Voulez-vous vraiment supprimer cette Inscription ?");
        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            // Récupérer l'ID de l inscription sélectionnée
            int id = this.ins.getId();

            // Supprimer l inscription de la base de données
            sif.supprimer(id);
        }

    }

    @FXML
    void open_UpdateInscription(ActionEvent event) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/gui/updateInscritFront.fxml"));
        Parent fxml = loader.load();

        // Get the controller of the next page
        updateInscritFrontController controller = loader.getController();

        // Pass the id of the formation
        controller.setIdInscFor(this.getId());

        Stage stage = new Stage();
        stage.setTitle("Update Inscription | Id : " + this.getId());
        stage.setScene(new Scene(fxml));
        stage.showAndWait();
    }



    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

    }


}
