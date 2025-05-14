package tn.esprit.controllers.reclamation.client;

import entities.Notification;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import tn.esprit.entities.Reclamation;
import services.ReclamationService;
import services.NotificationService;
import tn.esprit.utils.EmailSender;
import tn.esprit.controllers.BaseController;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.Date;

public class AddReclamationController extends BaseController {

    @FXML
    private TextField nameField;
    @FXML private ComboBox<String> typeCombo;
    @FXML private TextArea commentaireArea;
    @FXML private Label imageLabel;
    @FXML private Button browseBtn;
    @FXML private Button saveBtn;
    @FXML private Button cancelBtn;
    private File selectedImageFile;
    private final String USER_EMAIL = "hammamahmoud06@gmail.com";
    private final ReclamationService reclamationService = new ReclamationService();
    private final NotificationService notificationService = new NotificationService();

    @FXML
    public void initialize() {
          // Initialize base components from BaseController
        
        // Initialize form components
        typeCombo.getItems().addAll("Technical", "Medical", "Administrative", "Other");
        typeCombo.setValue("Technical");
        
        // Set up button handlers
        browseBtn.setOnAction(e -> handleBrowse());
        cancelBtn.setOnAction(e -> handleCancel());
        saveBtn.setOnAction(e -> handleSave());
    }

    private void handleSave() {
        try {
            String name = nameField.getText();
            String commentaire = commentaireArea.getText();

            // Validation
            if (!validateForm(name, commentaire)) {
                return;
            }

            // Create reclamation
            Reclamation reclamation = new Reclamation();
            reclamation.setName(name.trim());
            reclamation.setType(typeCombo.getValue());
            reclamation.setCommentaire(commentaire.trim());
            reclamation.setDateSoumission(LocalDate.now());

            // Handle image
            if (selectedImageFile != null && selectedImageFile.exists()) {
                String imagePath = saveImageFile(selectedImageFile);
                if (imagePath != null) {
                    reclamation.setImage(imagePath);
                }
            }

            // Save to database
            reclamationService.create(reclamation);
            
            // Create notification
            Notification notification = new Notification(
                "🆕 Nouvelle réclamation: " + name + " (" + typeCombo.getValue() + ")",
                new Date(),
                false
            );
            notificationService.ajouter(notification);

            // Send confirmation email
            sendReclamationConfirmationEmail(name, reclamation.getType(), commentaire);

            // Show success message and close
            showAlert("Succès", "Réclamation ajoutée avec succès!", Alert.AlertType.INFORMATION);
            ((Stage) saveBtn.getScene().getWindow()).close();

        } catch (Exception e) {
            showAlert("Erreur", "Une erreur est survenue: " + e.getMessage(), Alert.AlertType.ERROR);
            e.printStackTrace();
        }
    }
    
    private boolean validateForm(String name, String commentaire) {
        if (name == null || name.trim().isEmpty()) {
            showAlert("Erreur", "Le nom ne peut pas être vide", Alert.AlertType.ERROR);
            return false;
        }

        if (name.trim().length() < 3) {
            showAlert("Erreur", "Le nom doit contenir au moins 3 caractères", Alert.AlertType.ERROR);
            return false;
        }

        if (typeCombo.getValue() == null) {
            showAlert("Erreur", "Veuillez sélectionner un type", Alert.AlertType.ERROR);
            return false;
        }

        if (commentaire == null || commentaire.trim().isEmpty()) {
            showAlert("Erreur", "Le commentaire ne peut pas être vide", Alert.AlertType.ERROR);
            return false;
        }

        if (commentaire.trim().length() < 10) {
            showAlert("Erreur", "Le commentaire doit contenir au moins 10 caractères", Alert.AlertType.ERROR);
            return false;
        }

        return true;
    }

    private void sendReclamationConfirmationEmail(String clientName, String reclamationType, String reclamationDetails) {

        String clientEmail = USER_EMAIL; // Remplacez par l'email réel du client

        boolean emailSent = EmailSender.sendReclamationConfirmation(
                clientEmail,
                clientName,
                reclamationType,
                reclamationDetails
        );

        if (!emailSent) {
            System.err.println("Failed to send reclamation confirmation email");

        }
    }



    private String saveImageFile(File imageFile) {
        try {
            // Créer le répertoire cible s'il n'existe pas
            Path targetDir = Paths.get("src/main/resources/images/");
            if (!Files.exists(targetDir)) {
                Files.createDirectories(targetDir);
            }

            // Générer un nom de fichier unique
            String originalName = imageFile.getName();
            String extension = originalName.substring(originalName.lastIndexOf("."));
            String uniqueName = System.currentTimeMillis() + extension;

            // Copier le fichier
            Path destination = targetDir.resolve(uniqueName);
            Files.copy(imageFile.toPath(), destination, StandardCopyOption.REPLACE_EXISTING);

            return uniqueName;
        } catch (IOException e) {
            System.err.println("Erreur lors de la sauvegarde de l'image: " + e.getMessage());
            showAlert("Erreur", "Impossible de sauvegarder l'image: " + e.getMessage(), Alert.AlertType.ERROR);
            return null;
        }
    }

    private void handleBrowse() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Sélectionner une image");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg", "*.gif")
        );

        selectedImageFile = fileChooser.showOpenDialog(null);
        if (selectedImageFile != null) {
            if (selectedImageFile.exists()) {
                imageLabel.setText(selectedImageFile.getName());
            } else {
                showAlert("Erreur", "Le fichier sélectionné n'existe pas", Alert.AlertType.ERROR);
                selectedImageFile = null;
            }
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