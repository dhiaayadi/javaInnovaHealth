package tn.esprit.controllers.reclamation;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.stage.FileChooser;
import javafx.stage.FileChooser.ExtensionFilter;
import javafx.stage.Stage;

import tn.esprit.entities.Reclamation;
import services.ReclamationService;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;

public class EditReclamationController {

    @FXML private TextField nameField;
    @FXML private ComboBox<String> typeCombo;
    @FXML private DatePicker submissionDatePicker;
    @FXML private CheckBox resolvedCheck;
    @FXML private DatePicker resolutionDatePicker;
    @FXML private Label imageLabel;
    @FXML private Button browseBtn;
    @FXML private TextArea commentaireArea;
    @FXML private Button cancelBtn;
    @FXML private Button saveBtn;
    @FXML private Button backBtn;
    @FXML private Button homeBtn;

    private ReclamationService reclamationService;
    private int reclamationId;
    private String selectedImagePath;
    private String selectedImageName;
    private Reclamation currentReclamation;

    @FXML
    public void initialize() {
        // Initialize components
        reclamationService = new ReclamationService();
        typeCombo.getItems().addAll("Technique", "Service Client", "Facturation", "Médical", "Autre");
        
        // Set up event handlers
        resolvedCheck.setOnAction(event -> {
            resolutionDatePicker.setDisable(!resolvedCheck.isSelected());
            if (resolvedCheck.isSelected() && resolutionDatePicker.getValue() == null) {
                resolutionDatePicker.setValue(LocalDate.now());
            }
        });
        
        cancelBtn.setOnAction(event -> goToIndex());
        saveBtn.setOnAction(event -> saveReclamation());
        browseBtn.setOnAction(event -> browseImage());
    }

    public void loadReclamation(int id) {
        try {
            this.reclamationId = id;
            this.currentReclamation = reclamationService.getById(id);
            
            if (currentReclamation != null) {
                nameField.setText(currentReclamation.getName());
                typeCombo.setValue(currentReclamation.getType());
                submissionDatePicker.setValue(currentReclamation.getDateSoumission());
                commentaireArea.setText(currentReclamation.getCommentaire());
                
                boolean isResolved = currentReclamation.getDateResolution() != null;
                resolvedCheck.setSelected(isResolved);
                resolutionDatePicker.setDisable(!isResolved);
                
                if (isResolved) {
                    resolutionDatePicker.setValue(currentReclamation.getDateResolution());
                }
                
                if (currentReclamation.getImage() != null && !currentReclamation.getImage().isEmpty()) {
                    imageLabel.setText(currentReclamation.getImage());
                }
            } else {
                showAlert(AlertType.ERROR, "Erreur", "Impossible de charger les détails de la réclamation.");
                goToIndex();
            }
        } catch (Exception e) {
            e.printStackTrace();
            showAlert(AlertType.ERROR, "Erreur", "Une erreur s'est produite: " + e.getMessage());
            goToIndex();
        }
    }

    private void saveReclamation() {
        if (!validateInput()) {
            return;
        }
        
        try {
            // Use the current reclamation if it exists, otherwise create a new one
            Reclamation reclamation = (currentReclamation != null) ? currentReclamation : new Reclamation();
            
            reclamation.setName(nameField.getText().trim());
            reclamation.setType(typeCombo.getValue());
            reclamation.setCommentaire(commentaireArea.getText().trim());
            reclamation.setDateSoumission(submissionDatePicker.getValue());
            
            if (resolvedCheck.isSelected()) {
                reclamation.setDateResolution(resolutionDatePicker.getValue());
            } else {
                reclamation.setDateResolution(null);
            }
            
            // Handle image copying if a new image was selected
            if (selectedImagePath != null && !selectedImagePath.isEmpty()) {
                // Generate a unique name for the image if needed
                String imageName = selectedImageName;
                reclamation.setImage(imageName);
                
                // Copy the image to the resources directory
                Path source = Paths.get(selectedImagePath);
                Path targetDir = Paths.get("src/main/resources/images");
                
                // Create directory if it doesn't exist
                if (!Files.exists(targetDir)) {
                    Files.createDirectories(targetDir);
                }
                
                Path target = targetDir.resolve(imageName);
                Files.copy(source, target, StandardCopyOption.REPLACE_EXISTING);
            }
            
            // Save the reclamation to the database
            reclamationService.update(reclamation);
            
            // Show success message
            showAlert(AlertType.INFORMATION, "Succès", "La réclamation a été mise à jour avec succès.");
            
            // Navigate back to index
            goToIndex();
        } catch (Exception e) {
            e.printStackTrace();
            showAlert(AlertType.ERROR, "Erreur", "Une erreur s'est produite lors de l'enregistrement: " + e.getMessage());
        }
    }

    private boolean validateInput() {
        StringBuilder errorMessage = new StringBuilder();
        
        if (nameField.getText() == null || nameField.getText().trim().isEmpty()) {
            errorMessage.append("Le nom est obligatoire.\n");
        }
        
        if (typeCombo.getValue() == null) {
            errorMessage.append("Veuillez sélectionner un type de réclamation.\n");
        }
        
        if (submissionDatePicker.getValue() == null) {
            errorMessage.append("La date de soumission est obligatoire.\n");
        }
        
        if (commentaireArea.getText() == null || commentaireArea.getText().trim().isEmpty()) {
            errorMessage.append("Le commentaire est obligatoire.\n");
        }
        
        if (resolvedCheck.isSelected() && resolutionDatePicker.getValue() == null) {
            errorMessage.append("La date de résolution est obligatoire si la réclamation est résolue.\n");
        }
        
        if (errorMessage.length() > 0) {
            showAlert(AlertType.WARNING, "Champs obligatoires", errorMessage.toString());
            return false;
        }
        
        return true;
    }

    private void browseImage() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Sélectionner une image");
        fileChooser.getExtensionFilters().addAll(
            new ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg", "*.gif")
        );
        
        File selectedFile = fileChooser.showOpenDialog(browseBtn.getScene().getWindow());
        if (selectedFile != null) {
            selectedImagePath = selectedFile.getAbsolutePath();
            selectedImageName = selectedFile.getName();
            imageLabel.setText(selectedFile.getName());
        }
    }
    
    private void showAlert(AlertType alertType, String title, String content) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    @FXML
    public void goToIndex() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Reclamation/IndexReclamation.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) cancelBtn.getScene().getWindow();
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Error navigating back to index: " + e.getMessage());
        }
    }

    @FXML
    public void goToHome() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/gui/homepage.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) homeBtn.getScene().getWindow();
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Error navigating to homepage: " + e.getMessage());
            
            // Try alternate path as fallback
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/home.fxml"));
                Parent root = loader.load();
                Stage stage = (Stage) homeBtn.getScene().getWindow();
                Scene scene = new Scene(root);
                stage.setScene(scene);
                stage.show();
            } catch (IOException ex) {
                ex.printStackTrace();
                System.err.println("Error navigating to alternate homepage: " + ex.getMessage());
            }
        }
    }
} 