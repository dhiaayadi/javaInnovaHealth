package tn.esprit.controllers.reclamation.client;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import tn.esprit.entities.Reclamation;
import tn.esprit.services.ReclamationService;
import tn.esprit.utils.EmailSender;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;

public class AddReclamationController {

    @FXML
    private TextField nameField;
    @FXML private ComboBox<String> typeCombo;
    @FXML private TextArea commentaireArea;
    @FXML private Label imageLabel;
    @FXML private Button browseBtn;
    @FXML private Button saveBtn;
    @FXML private Button cancelBtn;
    private File selectedImageFile;
    private final String USER_EMAIL = "yasminetebib4@gmail.com" ;
    private final ReclamationService reclamationService = new ReclamationService();

    @FXML
    public void initialize() {
        typeCombo.getItems().addAll("Technical", "Billing", "Account", "Service", "Other");
        typeCombo.getSelectionModel().selectFirst();

        saveBtn.setOnAction(e -> handleSave());
        cancelBtn.setOnAction(e -> handleCancel());
        browseBtn.setOnAction(e -> handleBrowse());
    }

    private void handleSave() {
        try {
            String name = nameField.getText();
            String commentaire = commentaireArea.getText();

            // Validation des champs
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

            // Création de la réclamation
            Reclamation reclamation = new Reclamation();
            reclamation.setName(name.trim());
            reclamation.setType(typeCombo.getValue());
            reclamation.setCommentaire(commentaire.trim());
            reclamation.setDateSoumission(LocalDate.now());

            // Gestion de l'image
            if (selectedImageFile != null && selectedImageFile.exists()) {
                String imagePath = saveImageFile(selectedImageFile);
                if (imagePath != null) {
                    reclamation.setImage(imagePath);
                }
            }

            // Sauvegarde dans la base de données
            reclamationService.create(reclamation);
            sendReclamationConfirmationEmail(name, reclamation.getType(), commentaire);

            // Fermeture de la fenêtre
            ((Stage) saveBtn.getScene().getWindow()).close();
        } catch (Exception e) {
            showAlert("Erreur", "image ne peut pas etre null : " + e.getMessage(), Alert.AlertType.ERROR);
        }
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