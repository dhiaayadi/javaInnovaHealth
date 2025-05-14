package controller;

import entities.Categorie;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import services.ServiceCategorie;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;

public class updateCategorieController implements Initializable {

    @FXML
    private Button btnClearCategorie;

    @FXML
    private Button btnUpdateCategorie;

    @FXML
    private TextArea txtDescription;

    @FXML
    private TextField txtTitre;

    @FXML
    private AnchorPane updateCategoriePane;

    public CategorieManagementController categorieManagementController;

    public void setCategorieManagementController(CategorieManagementController controller) {
        this.categorieManagementController = controller;
    }


    Categorie categ;
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        FXMLLoader fxmlLoader = new FXMLLoader();
        fxmlLoader.setLocation(getClass().getResource("/gui/itemCategorie.fxml"));
        try {
            AnchorPane anchorPane = fxmlLoader.load();
            HBox hBox = (HBox) anchorPane.getChildren().get(0);
            itemCategorieController item = fxmlLoader.getController();
            ServiceCategorie sc = new ServiceCategorie();
            categ = sc.getById(item.getId());
            txtTitre.setText(categ.getNom());
            txtDescription.setText(categ.getDescription());

        } catch (IOException ex) {
            Logger.getLogger(itemCategorieController.class.getName()).log(Level.SEVERE, null, ex);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @FXML
    void UpdateCategorie(ActionEvent event) {
        //check if not empty
        if(event.getSource() == btnUpdateCategorie){
            if (txtTitre.getText().isEmpty() || txtDescription.getText().isEmpty())
            {
                Alert alert = new Alert(Alert.AlertType.WARNING);
                alert.setTitle("Information manquante");
                alert.setHeaderText(null);
                alert.setContentText("Vous devez remplir tous les détails concernant votre Categorie.");
                Optional<ButtonType> option = alert.showAndWait();

            } else {
                modifierCategorie();
                Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
                alert.setTitle("Modifiée avec succès");
                alert.setHeaderText(null);
                alert.setContentText("Votre Categorie a été modifiée avec succès.");
                Optional<ButtonType> option = alert.showAndWait();
                categorieManagementController.loadCategoriesList();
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

    void modifierCategorie(){
        String titre = txtTitre.getText();
        String description = txtDescription.getText();

        Categorie c = new Categorie(
                categ.getId(),
                titre, description);
        ServiceCategorie sc = new ServiceCategorie();
        sc.modifier(c);
    }

}
