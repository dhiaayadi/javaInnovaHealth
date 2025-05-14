package tn.esprit.controllers.DossierMedicale;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import tn.esprit.entities.DossierMedicale;
import tn.esprit.services.DossierMedicaleService;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;

public class EditDossierMedicaleController {

     @FXML private DatePicker dateField;
    @FXML private ComboBox<String> bloodGroupField;
    @FXML private ImageView patientImageView;
    @FXML private Button browseBtn;
    @FXML private Label imageNameLabel;
    @FXML private TextArea allergiesField;
    @FXML private TextArea antecedentsField;
    @FXML private TextArea traitementsField;
    @FXML private TextArea notesField;
    @FXML private Button updateBtn;
    @FXML private Button cancelBtn;

    private DossierMedicale currentDossier;
    private final DossierMedicaleService dossierService = new DossierMedicaleService();
    private static final String IMAGE_UPLOAD_DIR = "src/main/resources/images/";

    public void setDossierData(DossierMedicale dossier) {
        this.currentDossier = dossier;
        loadDossierData();
    }

    private void loadDossierData() {
        dateField.setValue(currentDossier.getDatecreation());
        bloodGroupField.setValue(currentDossier.getGroupe_sanguin());

        // Load image if exists
        if (currentDossier.getImage() != null && !currentDossier.getImage().isEmpty()) {
            loadPatientImage(currentDossier.getImage());
        }

        allergiesField.setText(currentDossier.getAllergies());
        antecedentsField.setText(currentDossier.getAntecedents_medecaux());
        traitementsField.setText(currentDossier.getTraitements_actuels());
        notesField.setText(currentDossier.getNotes());
    }

    private void loadPatientImage(String imageName) {
        try {
            // Try loading from resources (works in JAR)
            InputStream resourceStream = getClass().getResourceAsStream("/images/" + imageName);
            if (resourceStream != null) {
                patientImageView.setImage(new Image(resourceStream));
                resourceStream.close();
                imageNameLabel.setText(imageName);
                return;
            }

            // Fallback to filesystem path (for development)
            Path imagePath = Paths.get(IMAGE_UPLOAD_DIR + imageName);
            if (Files.exists(imagePath)) {
                patientImageView.setImage(new Image(imagePath.toUri().toString()));
                imageNameLabel.setText(imageName);
            }
        } catch (Exception e) {
            System.err.println("Error loading patient image: " + e.getMessage());
        }
    }

    @FXML
    public void initialize() {
        // Initialize blood group options
        bloodGroupField.getItems().addAll(
                "A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-", "Inconnu"
        );

        // Set up event handlers
        browseBtn.setOnAction(event -> handleBrowseImage());
        updateBtn.setOnAction(event -> handleUpdate());
        cancelBtn.setOnAction(event -> handleCancel());
    }

    private void handleBrowseImage() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Choisir une image du patient");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg", "*.gif")
        );

        File selectedFile = fileChooser.showOpenDialog(null);
        if (selectedFile != null) {
            try {
                // Load and display the image preview
                Image image = new Image(selectedFile.toURI().toString());
                patientImageView.setImage(image);
                imageNameLabel.setText(selectedFile.getName());

                // Save the file path for later update
                currentDossier.setImage(saveUploadedImage(selectedFile));
            } catch (Exception e) {
                showAlert("Erreur", "Impossible de charger l'image: " + e.getMessage(), Alert.AlertType.ERROR);
            }
        }
    }

    private String saveUploadedImage(File imageFile) throws IOException {
        // Create upload directory if it doesn't exist
        Path uploadDir = Paths.get(IMAGE_UPLOAD_DIR);
        if (!Files.exists(uploadDir)) {
            Files.createDirectories(uploadDir);
        }

        // Generate unique filename
        String fileName = System.currentTimeMillis() + "_" + imageFile.getName();
        Path destination = uploadDir.resolve(fileName);

        // Copy the file
        Files.copy(imageFile.toPath(), destination, StandardCopyOption.REPLACE_EXISTING);

        return fileName;
    }

    private void handleUpdate() {
        try {
            // Vérification des champs obligatoires
            if (dateField.getValue() == null) {
                showAlert("Erreur", "La date de création est obligatoire", Alert.AlertType.ERROR);
                return;
            }

            if (bloodGroupField.getValue() == null || bloodGroupField.getValue().isEmpty()) {
                showAlert("Erreur", "Le groupe sanguin est obligatoire", Alert.AlertType.ERROR);
                return;
            }

            if (allergiesField.getText() == null || allergiesField.getText().trim().isEmpty()) {
                showAlert("Erreur", "Le champ allergies est obligatoire", Alert.AlertType.ERROR);
                return;
            }

            if (antecedentsField.getText() == null || antecedentsField.getText().trim().isEmpty()) {
                showAlert("Erreur", "Le champ antécédents médicaux est obligatoire", Alert.AlertType.ERROR);
                return;
            }

            if (traitementsField.getText() == null || traitementsField.getText().trim().isEmpty()) {
                showAlert("Erreur", "Le champ traitements actuels est obligatoire", Alert.AlertType.ERROR);
                return;
            }

            if (notesField.getText() == null || notesField.getText().trim().isEmpty()) {
                showAlert("Erreur", "Le champ notes est obligatoire", Alert.AlertType.ERROR);
                return;
            }

            // Mise à jour du dossier avec les données du formulaire
            currentDossier.setDatecreation(dateField.getValue());
            currentDossier.setGroupe_sanguin(bloodGroupField.getValue());
            currentDossier.setAllergies(allergiesField.getText().trim());
            currentDossier.setAntecedents_medecaux(antecedentsField.getText().trim());
            currentDossier.setTraitements_actuels(traitementsField.getText().trim());
            currentDossier.setNotes(notesField.getText().trim());

            // Sauvegarde en base de données
            dossierService.update(currentDossier);

            showAlert("Succès", "Dossier médical mis à jour avec succès", Alert.AlertType.INFORMATION);
            closeWindow();
        } catch (Exception e) {
            showAlert("Erreur", "Erreur lors de la mise à jour du dossier: " + e.getMessage(), Alert.AlertType.ERROR);
            e.printStackTrace();
        }
    }

    private void handleCancel() {
        closeWindow();
    }

    private void closeWindow() {
        Stage stage = (Stage) cancelBtn.getScene().getWindow();
        stage.close();
    }

    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}