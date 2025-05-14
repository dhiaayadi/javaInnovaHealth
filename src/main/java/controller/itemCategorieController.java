package controller;

import entities.Categorie;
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
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import services.ServiceCategorie;
import services.ServiceFormation;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.util.Optional;
import java.util.ResourceBundle;

public class itemCategorieController implements Initializable {

    @FXML
    private Button btnModifierCategorie;

    @FXML
    private Button btnSupprimerCategorie;

    @FXML
    private AnchorPane itemCategoriePane;

    @FXML
    private Label labelDescription;

    @FXML
    private Label labelNom;

    public CategorieManagementController categorieManagementController;

    public void setCategorieManagementController(CategorieManagementController controller) {
        this.categorieManagementController = controller;
    }

    private static int id;

    public int getId(){
        return this.id;
    }


    Categorie categ;
    public void setData (Categorie categ){
        this.categ = categ;
        labelNom.setText(categ.getNom());
        labelDescription.setText(categ.getDescription());
        this.id=categ.getId();
    }


    @FXML
    void open_UpdateCategorie(ActionEvent event) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/gui/updateCategorie.fxml"));
        Parent root = loader.load();
        updateCategorieController updateController = loader.getController();
        updateController.setCategorieManagementController(categorieManagementController);
        Stage stage = new Stage();
        stage.setScene(new Scene(root));
        stage.setTitle("Update Formation");
        stage.show();
    }

    @FXML
    void supprimerCategorie(ActionEvent event) throws SQLException {
        ServiceCategorie sc = new ServiceCategorie();

        // Afficher une boîte de dialogue de confirmation
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmation");
        alert.setHeaderText("Voulez-vous vraiment supprimer cette Categorie ?");
        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            // Récupérer l'ID de la categorie sélectionnée
            int id = this.categ.getId();

            // Supprimer la categorie de la base de données
            sc.supprimer(id);
            categorieManagementController.loadCategoriesList();
        }

    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

    }
}
