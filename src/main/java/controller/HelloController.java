package controller;

import entities.User;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import javafx.scene.Scene;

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
    private Button btnServices;
    
    @FXML
    private Button btnRendezVous;
    
    @FXML
    private Button btnReclamations;
    
    @FXML
    private Button btnDossierMedical;
@FXML
private Button logout;
    @FXML
    private AnchorPane view_pages;
    private User currentUser;


    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        System.out.println(currentUser);
        if (logout != null) {
            logout.setOnAction(e -> logout());
        }
    }

    private void logout() {
        try {
            // Load the login page
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/login.fxml"));
            Parent root = loader.load();

            // Create a new scene with the loaded root
            Scene scene = new Scene(root);

            // Get the current stage and set the new scene
            Stage stage = (Stage) logout.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("Login Page");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    void switchForm(ActionEvent event) throws IOException {
        System.out.println(currentUser.getId());
        if(event.getSource()== btnFormation){

            Parent fxml= FXMLLoader.load(getClass().getResource("/gui/gestionFormation.fxml"));
            gestionFormationController gfc= new gestionFormationController();
            gfc.setUser(currentUser);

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
        }else if(event.getSource()==btnServices){
            Parent fxml= FXMLLoader.load(getClass().getResource("/Service.fxml"));
            view_pages.getChildren().removeAll();
            view_pages.getChildren().setAll(fxml);
        }else if(event.getSource()==btnDossierMedical){
            Parent fxml= FXMLLoader.load(getClass().getResource("/DossierMedicale/indexDossierMedicale.fxml"));
            view_pages.getChildren().removeAll();
            view_pages.getChildren().setAll(fxml);
        }else if(event.getSource()==btnReclamations){
            Parent fxml= FXMLLoader.load(getClass().getResource("/Reclamation/IndexReclamation.fxml"));
            view_pages.getChildren().removeAll();
            view_pages.getChildren().setAll(fxml);
        }else if(event.getSource()==btnRendezVous){
            Parent fxml= FXMLLoader.load(getClass().getResource("/RendezVousList.fxml"));
            view_pages.getChildren().removeAll();
            view_pages.getChildren().setAll(fxml);
        }

    }
    
    public void setUser(User currentUser) {
        this.currentUser = currentUser;
    }
}