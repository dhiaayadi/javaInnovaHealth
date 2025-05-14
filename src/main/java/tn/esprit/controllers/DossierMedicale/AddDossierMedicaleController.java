package tn.esprit.controllers.DossierMedicale;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;

public class AddDossierMedicaleController {

    @FXML private DatePicker dateField;
    @FXML private ComboBox<String> bloodGroupField;
    @FXML private Label imageNameLabel;
    @FXML private Button browseBtn;
    @FXML private ImageView patientImageView;
    @FXML private TextArea allergiesField;
    @FXML private TextArea antecedentsField;
    @FXML private TextArea traitementsField;
    @FXML private TextArea notesField;
    @FXML private Button cancelBtn;
    @FXML private Button saveBtn;
    @FXML private Button retourBtn;
    @FXML private VBox errorContainer;
    @FXML private Button HomeBtn;

    private File selectedImageFile;
    private final String IMAGES_DIR = "src/main/resources/DossierMedicale/images/";

    @FXML
    public void initialize() {
        // Set current date as default
        dateField.setValue(LocalDate.now());
        
        // Set up the image selection button
        browseBtn.setOnAction(event -> selectImage());
        
        // Set up save button
        saveBtn.setOnAction(event -> saveDossierMedical());
        
        // Set up cancel button to return to homepage
        cancelBtn.setOnAction(event -> returnToHomepage());
        
        // Set up retour button to return to homepage
        retourBtn.setOnAction(event -> returnToHomepage());
        
        // Initially hide error container
        errorContainer.setVisible(false);
        errorContainer.setManaged(false);
    }

    private void selectImage() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Patient Image");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg")
        );
        
        Stage stage = (Stage) browseBtn.getScene().getWindow();
        selectedImageFile = fileChooser.showOpenDialog(stage);
        
        if (selectedImageFile != null) {
            imageNameLabel.setText(selectedImageFile.getName());
            try {
                Image image = new Image(selectedImageFile.toURI().toString());
                patientImageView.setImage(image);
            } catch (Exception e) {
                showError("Failed to load image: " + e.getMessage());
            }
        }
    }

    private void saveDossierMedical() {
        // Clear previous errors
        errorContainer.getChildren().clear();
        
        // Validate required fields
        boolean hasErrors = false;
        
        if (dateField.getValue() == null) {
            addError("Date is required");
            hasErrors = true;
        }
        
        if (bloodGroupField.getValue() == null || bloodGroupField.getValue().isEmpty()) {
            addError("Blood group is required");
            hasErrors = true;
        }
        
        if (hasErrors) {
            errorContainer.setVisible(true);
            errorContainer.setManaged(true);
            return;
        }
        
        // Create a DossierMedicale object with form data
        tn.esprit.entities.DossierMedicale dossier = new tn.esprit.entities.DossierMedicale();
        dossier.setDatecreation(dateField.getValue());
        dossier.setGroupe_sanguin(bloodGroupField.getValue());
        dossier.setAllergies(allergiesField.getText());
        dossier.setAntecedents_medecaux(antecedentsField.getText());
        dossier.setTraitements_actuels(traitementsField.getText());
        dossier.setNotes(notesField.getText());
        
        // Save the image if one was selected
        String savedImagePath = null;
        if (selectedImageFile != null) {
            try {
                // Create directory if it doesn't exist
                File directory = new File(IMAGES_DIR);
                if (!directory.exists()) {
                    directory.mkdirs();
                }
                
                // Generate unique filename
                String uniqueFileName = System.currentTimeMillis() + "_" + selectedImageFile.getName();
                Path targetPath = Paths.get(IMAGES_DIR + uniqueFileName);
                
                // Copy the file
                Files.copy(selectedImageFile.toPath(), targetPath, StandardCopyOption.REPLACE_EXISTING);
                savedImagePath = uniqueFileName;
                dossier.setImage(savedImagePath);
                
                System.out.println("Image saved to: " + targetPath.toString());
            } catch (IOException e) {
                showError("Failed to save image: " + e.getMessage());
                e.printStackTrace();
                return;
            }
        }
        
        // Save to database using the service
        try {
            tn.esprit.services.DossierMedicaleService service = new tn.esprit.services.DossierMedicaleService();
            service.add(dossier);
            
            System.out.println("Dossier added successfully with ID: " + dossier.getId());
            
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Success");
            alert.setHeaderText("Dossier Médical Created");
            alert.setContentText("The medical record has been successfully created with ID: " + dossier.getId());
            alert.showAndWait();
            
            returnToIndexPage();
        } catch (Exception e) {
            showError("Failed to save dossier: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void addError(String errorMessage) {
        Label errorLabel = new Label(errorMessage);
        errorLabel.setStyle("-fx-text-fill: #d32f2f;");
        errorContainer.getChildren().add(errorLabel);
    }
    
    private void showError(String message) {
        errorContainer.getChildren().clear();
        addError(message);
        errorContainer.setVisible(true);
        errorContainer.setManaged(true);
    }
    
    private void returnToHomepage() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/HomeFront.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) cancelBtn.getScene().getWindow();
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            showError("Error returning to homepage: " + e.getMessage());
        }
    }
    
    private void returnToIndexPage() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/DossierMedicale/indexDossierMedicale.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) cancelBtn.getScene().getWindow();
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            showError("Error returning to index page: " + e.getMessage());
        }
    }
} 