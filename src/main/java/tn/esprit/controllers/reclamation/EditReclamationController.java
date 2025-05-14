package tn.esprit.controllers.reclamation;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import tn.esprit.entities.Reclamation;
import tn.esprit.services.ReclamationService;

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
    @FXML private TextArea commentaireArea;
    @FXML private Label imageLabel;
    @FXML private Button browseBtn;
    @FXML private Button saveBtn;
    @FXML private Button cancelBtn;
    @FXML private DatePicker submissionDatePicker;
    @FXML private DatePicker resolutionDatePicker;
    @FXML private CheckBox resolvedCheck;

    private Reclamation reclamation;
    private final ReclamationService reclamationService = new ReclamationService();
    private File selectedImageFile;

    @FXML
    public void initialize() {
        // Initialize type dropdown
        typeCombo.getItems().addAll("Technical", "Billing", "Account", "Service", "Other");

        // Set up button actions
        saveBtn.setOnAction(e -> handleSave());
        cancelBtn.setOnAction(e -> handleCancel());
        browseBtn.setOnAction(e -> handleBrowse());
        resolvedCheck.setOnAction(e -> updateResolutionDate());
    }

    public void setReclamationData(Reclamation reclamation) {
        this.reclamation = reclamation;
        loadReclamationData();
    }

    private void loadReclamationData() {
        nameField.setText(reclamation.getName());
        typeCombo.setValue(reclamation.getType());
        commentaireArea.setText(reclamation.getCommentaire());
        submissionDatePicker.setValue(reclamation.getDateSoumission());

        if (reclamation.getDateResolution() != null) {
            resolutionDatePicker.setValue(reclamation.getDateResolution());
            resolvedCheck.setSelected(true);
        }

        if (reclamation.getImage() != null && !reclamation.getImage().isEmpty()) {
            imageLabel.setText(reclamation.getImage());
        }
    }

    private void handleSave() {
        try {
            String name = nameField.getText();
            String commentaire = commentaireArea.getText();

            // === Contrôles de saisie ===
            if (name == null || name.trim().isEmpty()) {
                showAlert("Erreur", "Le nom ne peut pas être vide", Alert.AlertType.ERROR);
                return;
            }

            if (name.trim().length() < 3) {
                showAlert("Erreur", "Le nom doit contenir au moins 3 caractères", Alert.AlertType.ERROR);
                return;
            }

            if (typeCombo.getValue() == null) {
                showAlert("Erreur", "Veuillez sélectionner un type", Alert.AlertType.ERROR);
                return;
            }

            if (commentaire == null || commentaire.trim().isEmpty()) {
                showAlert("Erreur", "Le commentaire ne peut pas être vide", Alert.AlertType.ERROR);
                return;
            }

            if (commentaire.trim().length() < 10) {
                showAlert("Erreur", "Le commentaire doit contenir au moins 10 caractères", Alert.AlertType.ERROR);
                return;
            }

            if (submissionDatePicker.getValue() == null) {
                showAlert("Erreur", "La date de soumission est obligatoire", Alert.AlertType.ERROR);
                return;
            }

            if (resolvedCheck.isSelected() && resolutionDatePicker.getValue() == null) {
                showAlert("Erreur", "Veuillez sélectionner une date de résolution", Alert.AlertType.ERROR);
                return;
            }

            // === Mise à jour de l'objet Réclamation ===
            reclamation.setName(name.trim());
            reclamation.setType(typeCombo.getValue());
            reclamation.setCommentaire(commentaire.trim());
            reclamation.setDateSoumission(submissionDatePicker.getValue());

            if (resolvedCheck.isSelected()) {
                reclamation.setDateResolution(resolutionDatePicker.getValue());
            } else {
                reclamation.setDateResolution(null);
            }

            // === Gestion de l'image si elle a changé ===
            if (selectedImageFile != null && selectedImageFile.exists()) {
                String imagePath = saveImageFile(selectedImageFile);
                if (imagePath != null) {
                    reclamation.setImage(imagePath);
                }
            }

            // === Enregistrement en base de données ===
            reclamationService.update(reclamation);

            // === Fermeture de la fenêtre ===
            ((Stage) saveBtn.getScene().getWindow()).close();
        } catch (Exception e) {
            showAlert("Erreur", "Échec de la mise à jour de la réclamation : " + e.getMessage(), Alert.AlertType.ERROR);
            e.printStackTrace();
        }
    }

    private String saveImageFile(File imageFile) throws IOException {
        String fileName = imageFile.getName();
        Path targetDir = Paths.get("src/main/resources/images/");

        if (!Files.exists(targetDir)) {
            Files.createDirectories(targetDir);
        }

        Path destination = targetDir.resolve(fileName);
        Files.copy(imageFile.toPath(), destination, StandardCopyOption.REPLACE_EXISTING);
        return fileName;
    }

    private void handleBrowse() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Image");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.gif")
        );

        selectedImageFile = fileChooser.showOpenDialog(null);
        if (selectedImageFile != null) {
            imageLabel.setText(selectedImageFile.getName());
        }
    }

    private void updateResolutionDate() {
        if (resolvedCheck.isSelected()) {
            resolutionDatePicker.setValue(java.time.LocalDate.now());
        } else {
            resolutionDatePicker.setValue(null);
        }
    }

    private void handleCancel() {
        ((Stage) cancelBtn.getScene().getWindow()).close();
    }

    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

}