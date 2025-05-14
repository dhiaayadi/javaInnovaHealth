package controller;

import entities.Categorie;
import entities.Formation;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.stage.FileChooser;
import services.ServiceCategorie;
import services.ServiceFormation;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.sql.SQLException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;

public class updateFormationController implements Initializable {

    @FXML
    private Button btnClearFormation;

    @FXML
    private Button btnUpdateFormation;

    @FXML
    private Button btnUpload;

    @FXML
    private ImageView imageInput;

    @FXML
    private ComboBox<String> txtCateg;

    @FXML
    private DatePicker txtDateDebut;

    @FXML
    private DatePicker txtDateFin;

    @FXML
    private TextArea txtDescription;

    @FXML
    private TextField txtLieu;

    @FXML
    private TextField txtPrix;

    @FXML
    private TextField txtTitre;

    @FXML
    private AnchorPane updateFormationPane;
    private FormationManagementController formationManagementController;


    ServiceCategorie sc = new ServiceCategorie();
    List<Categorie> categs = sc.Show();
    private int idCateg=-1;


    private File selectedImageFile;
    private String imageName = null ;
    public void setFormationManagementController(FormationManagementController controller) {
        this.formationManagementController = controller;
    }
    @FXML
    void ajouterImage(ActionEvent event) throws IOException {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Choisir une image");
        fileChooser.getExtensionFilters().addAll(new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg", "*.gif"));
        selectedImageFile = fileChooser.showOpenDialog(imageInput.getScene().getWindow());
        if (selectedImageFile != null) {
            Image image = new Image(selectedImageFile.toURI().toString());
            imageInput.setImage(image);

            // Générer un nom de fichier unique pour l'image
            String uniqueID = UUID.randomUUID().toString();
            String extension = selectedImageFile.getName().substring(selectedImageFile.getName().lastIndexOf("."));
            imageName = uniqueID + extension;

            Path destination = Paths.get(System.getProperty("user.dir"), "src", "main", "java", "uploads", imageName);
            Files.copy(selectedImageFile.toPath(), destination, StandardCopyOption.REPLACE_EXISTING);

        }
    }



    Formation form;
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        Map<String, Integer> valuesMap = new HashMap<>();
        for(Categorie c : categs){
            txtCateg.getItems().add(c.getNom());
            valuesMap.put(c.getNom(),c.getId());
        }

        txtCateg.setOnAction(event ->{
            String SelectedOption = null;
            SelectedOption = txtCateg.getValue();
            int SelectedValue = 0;
            SelectedValue = valuesMap.get(SelectedOption);
            idCateg = SelectedValue;
        });


        FXMLLoader fxmlLoader = new FXMLLoader();
        fxmlLoader.setLocation(getClass().getResource("/gui/itemFormation.fxml"));
        try {
            AnchorPane anchorPane = fxmlLoader.load();
            HBox hBox = (HBox) anchorPane.getChildren().get(0);
            itemFormationController item = fxmlLoader.getController();
            ServiceFormation sf = new ServiceFormation();
            form = sf.getById(item.getId());
            idCateg = form.getCategorie_id();
            txtCateg.setValue(sc.getById(idCateg).getNom());
            txtTitre.setText(form.getTitre());
            txtDescription.setText(form.getDescription());

            /* Convert DateDebut to LocalDate */
            Date dateDebut = form.getDate_debut();
            LocalDate localDateDD = null;
            if (dateDebut instanceof java.sql.Date) {
                localDateDD =  ((java.sql.Date) dateDebut).toLocalDate();
            } else {
                localDateDD = dateDebut.toInstant()
                        .atZone(ZoneId.systemDefault())
                        .toLocalDate();
            }
            txtDateDebut.setValue(localDateDD);
            /* FIN */


            /* Convert DateFin to LocalDate */
            Date dateFin = form.getDate_fin();
            LocalDate localDateDF = null;
            if (dateFin instanceof java.sql.Date) {
                localDateDF =  ((java.sql.Date) dateFin).toLocalDate();
            } else {
                localDateDF = dateFin.toInstant()
                        .atZone(ZoneId.systemDefault())
                        .toLocalDate();
            }
            txtDateFin.setValue(localDateDD);
            /* FIN */


            txtLieu.setText(form.getLieu());
            txtPrix.setText(String.valueOf(form.getPrix()));
            imageInput.setImage(new Image("file:/Users/elatebourbi/Desktop/projetpi_gestionformation 2/src/main/java/uploads/"+form.getImage()));
            imageName = form.getImage();

        } catch (IOException ex) {
            Logger.getLogger(itemFormationController.class.getName()).log(Level.SEVERE, null, ex);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @FXML
    void UpdateFormation(ActionEvent event) {
        //check if not empty
        if(event.getSource() == btnUpdateFormation){
            if (txtTitre.getText().isEmpty() || txtLieu.getText().isEmpty() || txtDescription.getText().isEmpty()
                    || txtPrix.getText().isEmpty() || imageName == null || idCateg == -1)
            {
                Alert alert = new Alert(Alert.AlertType.WARNING);
                alert.setTitle("Information manquante");
                alert.setHeaderText(null);
                alert.setContentText("Vous devez remplir tous les détails concernant votre Formation.");
                Optional<ButtonType> option = alert.showAndWait();

            } else {
                modifierFormation();
                Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
                alert.setTitle("Modifiée avec succès");
                alert.setHeaderText(null);
                alert.setContentText("Votre Formation a été modifiée avec succès.");
                Optional<ButtonType> option = alert.showAndWait();
                formationManagementController.loadFormationsList();
            }
        }
        if(event.getSource() == btnClearFormation){
            clearFieldFormation();
        }
    }



    @FXML
    void clearFieldFormation() {
        txtTitre.clear();
        txtDescription.clear();
        txtDateDebut.getEditor().clear();
        txtDateFin.getEditor().clear();
        txtPrix.clear();
        txtLieu.clear();
        imageInput.setImage(null);
    }


    private void modifierFormation() {
        // From Formulaire
        int categorie_id = idCateg;
        String titre = txtTitre.getText();
        String description = txtDescription.getText();
        Date date_debut = null;
        try {
            LocalDate localDate = txtDateDebut.getValue();
            if (localDate != null) {
                Instant instant = Instant.from(localDate.atStartOfDay(ZoneId.systemDefault()));
                date_debut = Date.from(instant);
            }
        }catch (Exception e) {
            e.printStackTrace();
        }
        Date date_fin = null;
        try {
            LocalDate localDate = txtDateFin.getValue();
            if (localDate != null) {
                Instant instant = Instant.from(localDate.atStartOfDay(ZoneId.systemDefault()));
                date_fin = Date.from(instant);
            }
        }catch (Exception e) {
            e.printStackTrace();
        }
        String lieu = txtLieu.getText();
        int prix = Integer.parseInt(txtPrix.getText());
        String image = imageName;


        Formation formation = new Formation(
                form.getId(),
                categorie_id, titre, description, date_debut, date_fin, lieu, prix, image);
        ServiceFormation sf = new ServiceFormation();
        sf.modifier(formation);
    }

}
