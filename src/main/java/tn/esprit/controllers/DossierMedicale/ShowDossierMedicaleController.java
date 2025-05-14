package tn.esprit.controllers.DossierMedicale;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.Button;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import tn.esprit.entities.DossierMedicale;
import tn.esprit.entities.RapportMedicale;
import tn.esprit.services.RapportMedicaleService;
import tn.esprit.utils.DossierMedicalPDFGenerator;

import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;


public class ShowDossierMedicaleController implements Initializable {
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        downloadDossierBtn.setOnAction(e -> downloadDossierMedical());
    }

    private void downloadDossierMedical() {
        try {
            // Générer le PDF
            File pdfFile = DossierMedicalPDFGenerator.generateDossierMedicalPDF(dossier);

            // Demander où sauvegarder
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Enregistrer le dossier médical");
            fileChooser.setInitialFileName("dossier_medical_" + dossier.getId() + ".pdf");
            fileChooser.getExtensionFilters().add(
                    new FileChooser.ExtensionFilter("Fichiers PDF", "*.pdf"));

            File destination = fileChooser.showSaveDialog(downloadDossierBtn.getScene().getWindow());

            if (destination != null) {
                // Copier le fichier temporaire vers la destination choisie
                Files.copy(pdfFile.toPath(), destination.toPath(), StandardCopyOption.REPLACE_EXISTING);

                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Téléchargement réussi");
                alert.setHeaderText(null);
                alert.setContentText("Le dossier médical a été sauvegardé avec succès.");
                alert.showAndWait();
            }

            // Supprimer le fichier temporaire
            pdfFile.delete();
        } catch (Exception e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Erreur");
            alert.setHeaderText("Erreur lors de la génération du PDF");
            alert.setContentText("Une erreur est survenue : " + e.getMessage());
            alert.showAndWait();
            e.printStackTrace();
        }
    }
    
    private static final String IMAGES_DIR = "/images/";
    private static final String DEFAULT_IMAGE = IMAGES_DIR + "default-patient.png";

    // FXML Injections
    @FXML private Button downloadDossierBtn;
    @FXML private Label dossierIdLabel;
    @FXML private Label dateLabel;
    @FXML private Label bloodLabel;
    @FXML private TextArea allergiesArea;
    @FXML private TextArea antecedentsArea;
    @FXML private TextArea traitementsArea;
    @FXML private TextArea notesArea;
    @FXML private ImageView imageView;
    @FXML private VBox rapportsContainer;
    @FXML private Label noRapportsLabel;
    @FXML private Button addRapportBtn;
    @FXML private VBox imageContainer;
    @FXML private ImageView imageview;
    @FXML private ImageView homeBtn;
    // Data
    private DossierMedicale dossier;
    private final RapportMedicaleService rapportService = new RapportMedicaleService();

    // Initialization methods
    public void setDossier(DossierMedicale dossier) {
        if (dossier == null) {
            throw new IllegalArgumentException("Dossier cannot be null");
        }
        this.dossier = dossier;
        loadDossierData();
        loadRapports();
        setqrcode(imageview);
    }

    public void setqrcode(ImageView qrCodeImageView){
        qrCodeImageView.setFitWidth(100);
        qrCodeImageView.setFitHeight(100);
        try {
            String qrData = "Groupe sanguin: " + dossier.getGroupe_sanguin() + "\n" +
                    "Note: " + dossier.getNotes() + "\n" +
                    "Date cretion : " + dossier.getDatecreation() + "\n" ;

            File qrCodeFile = generateQRCodeImage(qrData);
            Image qrImage = new Image(qrCodeFile.toURI().toString());
            qrCodeImageView.setImage(qrImage);

            // Add hover effect
            qrCodeImageView.setOnMouseEntered(e -> qrCodeImageView.setStyle("-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.4), 10, 0, 0, 0);"));
            qrCodeImageView.setOnMouseExited(e -> qrCodeImageView.setStyle(""));

            qrCodeFile.delete(); // Clean up temporary file
        } catch (Exception e) {
            System.err.println("Error generating QR code: " + e.getMessage());
            qrCodeImageView.setImage(null);
        }
    }

    private File generateQRCodeImage(String text) throws Exception {
        String filePath = System.getProperty("java.io.tmpdir") + "/formation-qr-" + System.currentTimeMillis() + ".png";
        int width = 300;
        int height = 300;
        String fileType = "png";

        Map<EncodeHintType, Object> hints = new HashMap<>();
        hints.put(EncodeHintType.MARGIN, 2);

        BitMatrix bitMatrix = new MultiFormatWriter().encode(text, BarcodeFormat.QR_CODE, width, height, hints);
        File qrFile = new File(filePath);
        MatrixToImageWriter.writeToPath(bitMatrix, fileType, qrFile.toPath());

        return qrFile;
    }

    private void setTextAreaContent(TextArea area, String content, String defaultText) {
        area.setText(content != null && !content.isEmpty() ? content : defaultText);
    }

    private void loadImage(String imagePath) {
        try {
            Path fullImagePath = Paths.get("src/main/resources/images/", imagePath);
            if (Files.exists(fullImagePath)) {
                Image image = new Image(fullImagePath.toUri().toString());
                imageView.setImage(image);
                imageContainer.getChildren().clear();
                imageContainer.getChildren().add(imageView);
            } else {
                showAlert("Image Not Found", "The image could not be found at: " + fullImagePath, Alert.AlertType.WARNING);
            }
        } catch (Exception e) {
            showAlert("Error", "Failed to load image: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void loadDossierData() {
        // Basic information
        dossierIdLabel.setText(String.format("Dossier #%d", dossier.getId()));
        dateLabel.setText(dossier.getDatecreation() != null ? dossier.getDatecreation().toString() : "Non spécifié");
        bloodLabel.setText(dossier.getGroupe_sanguin() != null ? dossier.getGroupe_sanguin() : "Non spécifié");

        // Medical information
        setTextAreaContent(allergiesArea, dossier.getAllergies(), "Aucune allergie connue");
        setTextAreaContent(antecedentsArea, dossier.getAntecedents_medecaux(), "Aucun antécédent");
        setTextAreaContent(traitementsArea, dossier.getTraitements_actuels(), "Aucun traitement en cours");
        setTextAreaContent(notesArea, dossier.getNotes(), "Aucune note supplémentaire");

        // Load image
        if (dossier.getImage() != null && !dossier.getImage().isEmpty()) {
            loadPatientImage(dossier.getImage());
        } else {
            setDefaultImage();
        }
    }

    private void loadPatientImage(String imageName) {
        try {
            // First try loading from resources (works in JAR)
            InputStream resourceStream = getClass().getResourceAsStream("/images/" + imageName);
            if (resourceStream != null) {
                Image image = new Image(resourceStream);
                imageView.setImage(image);
                resourceStream.close();
                return;
            }

            // Fallback to filesystem path (for development)
            Path imagePath = Paths.get("src/main/resources/images/" + imageName);
            if (Files.exists(imagePath)) {
                Image image = new Image(imagePath.toUri().toString());
                imageView.setImage(image);
                return;
            }

            // If both attempts fail, use default image
            setDefaultImage();
        } catch (Exception e) {
            logError("Error loading patient image", e);
            setDefaultImage();
        }
    }

    private void setDefaultImage() {
        try {
            // Try loading default image from resources
            InputStream defaultStream = getClass().getResourceAsStream("/images/default-patient.png");
            if (defaultStream != null) {
                Image defaultImage = new Image(defaultStream);
                imageView.setImage(defaultImage);
                defaultStream.close();
            } else {
                // If default image not found, clear the ImageView
                imageView.setImage(null);
                Label noImageLabel = new Label("No image available");
                noImageLabel.setStyle("-fx-text-fill: #777; -fx-font-style: italic;");
                imageContainer.getChildren().clear();
                imageContainer.getChildren().add(noImageLabel);
            }
        } catch (Exception e) {
            logError("Error setting default image", e);
            imageView.setImage(null);
        }
    }

    private void loadRapports() {
        rapportsContainer.getChildren().clear();
        
        List<RapportMedicale> rapports = rapportService.getRapportsByDossier(dossier.getId());
        
        if (rapports.isEmpty()) {
            if (noRapportsLabel != null) {
                noRapportsLabel.setVisible(true);
            }
        } else {
            if (noRapportsLabel != null) {
                noRapportsLabel.setVisible(false);
            }
            
            rapports.forEach(rapport -> {
                VBox rapportCard = createRapportCard(rapport);
                rapportsContainer.getChildren().add(rapportCard);
            });
        }
    }

    private VBox createRapportCard(RapportMedicale rapport) {
        VBox card = new VBox(10);
        card.setStyle("-fx-background-color: white; -fx-padding: 15; -fx-border-radius: 5; -fx-background-radius: 5; -fx-border-color: #ddd;");
        
        // Header section
        Label titleLabel = new Label("Rapport #" + rapport.getId());
        titleLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 16px;");
        
        Label dateLabel = new Label("Date: " + formatDate(rapport.getDate_creation()));
        dateLabel.setStyle("-fx-text-fill: #666;");
        
        // Content section
        TextArea contentArea = new TextArea(rapport.getContenu());
        contentArea.setWrapText(true);
        contentArea.setEditable(false);
        contentArea.setPrefRowCount(5);
        contentArea.setStyle("-fx-background-color: #f9f9f9; -fx-border-color: #ddd;");
        VBox.setVgrow(contentArea, Priority.ALWAYS);
        
        // File section (if present)
        VBox fileBox = new VBox(5);
        if (rapport.getFichier() != null && !rapport.getFichier().isEmpty()) {
            HBox fileRow = new HBox(10);
            fileRow.setAlignment(Pos.CENTER_LEFT);
            
            Label fileLabel = new Label("Fichier annexe: " + rapport.getFichier());
            fileLabel.setStyle("-fx-text-fill: #555;");
            
            Button viewBtn = new Button("Voir");
            viewBtn.setStyle("-fx-background-color: #4285F4; -fx-text-fill: white;");
            viewBtn.setOnAction(e -> viewFile(rapport.getFichier()));
            
            Button downloadBtn = new Button("Télécharger");
            downloadBtn.setStyle("-fx-background-color: #0F9D58; -fx-text-fill: white;");
            downloadBtn.setOnAction(e -> downloadFile(rapport));
            
            fileRow.getChildren().addAll(fileLabel, viewBtn, downloadBtn);
            fileBox.getChildren().add(fileRow);
        }
        
        // Action buttons
        HBox actionBox = new HBox(10);
        actionBox.setAlignment(Pos.CENTER_RIGHT);
        
        Button editBtn = new Button("Modifier");
        editBtn.setStyle("-fx-background-color: #4285F4; -fx-text-fill: white;");
        editBtn.setOnAction(e -> editRapport(rapport));
        
        Button deleteBtn = new Button("Supprimer");
        deleteBtn.setStyle("-fx-background-color: #DB4437; -fx-text-fill: white;");
        deleteBtn.setOnAction(e -> deleteRapport(rapport));
        
        actionBox.getChildren().addAll(editBtn, deleteBtn);
        
        card.getChildren().addAll(titleLabel, dateLabel, contentArea, fileBox, actionBox);
        return card;
    }

    private String formatDate(LocalDateTime date) {
        if (date == null) return "Date inconnue";
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        return date.format(formatter);
    }

    private void downloadFile(RapportMedicale rapport) {
        try {
            if (rapport.getFichier() == null || rapport.getFichier().isEmpty()) {
                showAlert("Erreur", "Aucun fichier disponible pour ce rapport", Alert.AlertType.WARNING);
                return;
            }
            
            // Source path
            Path sourcePath = Paths.get("src/main/resources/fichiers_rapports", rapport.getFichier());
            if (!Files.exists(sourcePath)) {
                showAlert("Erreur", "Le fichier n'existe pas: " + sourcePath, Alert.AlertType.ERROR);
                return;
            }
            
            // Choose destination
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Enregistrer le fichier");
            fileChooser.setInitialFileName(rapport.getFichier());
            File destFile = fileChooser.showSaveDialog(null);
            
            if (destFile != null) {
                Files.copy(sourcePath, destFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
                showAlert("Succès", "Fichier téléchargé avec succès", Alert.AlertType.INFORMATION);
            }
        } catch (Exception e) {
            showAlert("Erreur", "Erreur lors du téléchargement: " + e.getMessage(), Alert.AlertType.ERROR);
            logError("Error downloading file", e);
        }
    }

    private void editRapport(RapportMedicale rapport) {
        try {
            Dialog<RapportMedicale> dialog = new Dialog<>();
            dialog.setTitle("Modifier le rapport");
            dialog.setHeaderText("Modifier le rapport #" + rapport.getId());
            
            ButtonType saveButtonType = new ButtonType("Enregistrer", ButtonBar.ButtonData.OK_DONE);
            dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);
            
            GridPane grid = new GridPane();
            grid.setHgap(10);
            grid.setVgap(10);
            grid.setPadding(new Insets(20, 150, 10, 10));
            
            TextArea contentArea = new TextArea(rapport.getContenu());
            contentArea.setWrapText(true);
            contentArea.setPrefRowCount(10);
            
            Label fileLabel = new Label("Fichier actuel: " + (rapport.getFichier() != null ? rapport.getFichier() : "Aucun"));
            
            Button browseButton = new Button("Changer le fichier");
            AtomicReference<File> selectedFile = new AtomicReference<>();
            
            browseButton.setOnAction(e -> {
                FileChooser fileChooser = new FileChooser();
                fileChooser.setTitle("Sélectionner un fichier");
                File file = fileChooser.showOpenDialog(dialog.getOwner());
                if (file != null) {
                    selectedFile.set(file);
                    fileLabel.setText("Nouveau fichier: " + file.getName());
                }
            });
            
            grid.add(new Label("Contenu:"), 0, 0);
            grid.add(contentArea, 1, 0);
            grid.add(fileLabel, 1, 1);
            grid.add(browseButton, 1, 2);
            
            dialog.getDialogPane().setContent(grid);
            
            Platform.runLater(contentArea::requestFocus);
            
            dialog.setResultConverter(dialogButton -> {
                if (dialogButton == saveButtonType) {
                    RapportMedicale updatedRapport = new RapportMedicale();
                    updatedRapport.setId(rapport.getId());
                    updatedRapport.setContenu(contentArea.getText());
                    updatedRapport.setFichier(rapport.getFichier()); // Keep original file by default
                    
                    // If a new file was selected
                    if (selectedFile.get() != null) {
                        try {
                            String newFilename = saveRapportFile(selectedFile.get());
                            updatedRapport.setFichier(newFilename);
                        } catch (Exception ex) {
                            logError("Error saving new file", ex);
                            showAlert("Erreur", "Impossible de sauvegarder le fichier: " + ex.getMessage(), Alert.AlertType.ERROR);
                        }
                    }
                    
                    return updatedRapport;
                }
                return null;
            });
            
            dialog.showAndWait().ifPresent(updatedRapport -> {
                try {
                    rapportService.update(updatedRapport);
                    loadRapports(); // Refresh the list
                    showAlert("Succès", "Rapport mis à jour avec succès", Alert.AlertType.INFORMATION);
                } catch (Exception e) {
                    logError("Error updating rapport", e);
                    showAlert("Erreur", "Erreur lors de la mise à jour: " + e.getMessage(), Alert.AlertType.ERROR);
                }
            });
        } catch (Exception e) {
            logError("Error in edit dialog", e);
            showAlert("Erreur", "Erreur lors de l'ouverture du dialogue: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private String saveRapportFile(File file) throws IOException {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String filename = timestamp + "_" + file.getName();
        
        Path targetDir = Paths.get("src/main/resources/fichiers_rapports");
        if (!Files.exists(targetDir)) {
            Files.createDirectories(targetDir);
        }
        
        Path targetPath = targetDir.resolve(filename);
        Files.copy(file.toPath(), targetPath, StandardCopyOption.REPLACE_EXISTING);
        
        return filename;
    }

    private void deleteRapport(RapportMedicale rapport) {
        Alert confirmDialog = new Alert(Alert.AlertType.CONFIRMATION);
        confirmDialog.setTitle("Confirmation");
        confirmDialog.setHeaderText("Supprimer le rapport #" + rapport.getId());
        confirmDialog.setContentText("Êtes-vous sûr de vouloir supprimer ce rapport? Cette action est irréversible.");
        
        confirmDialog.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    rapportService.delete(rapport.getId());
                    // Delete associated file if it exists
                    if (rapport.getFichier() != null && !rapport.getFichier().isEmpty()) {
                        try {
                            Path filePath = Paths.get("src/main/resources/fichiers_rapports", rapport.getFichier());
                            Files.deleteIfExists(filePath);
                        } catch (IOException e) {
                            logError("Failed to delete file", e);
                        }
                    }
                    loadRapports(); // Refresh list
                    showAlert("Succès", "Rapport supprimé avec succès", Alert.AlertType.INFORMATION);
                } catch (Exception e) {
                    logError("Error deleting rapport", e);
                    showAlert("Erreur", "Erreur lors de la suppression: " + e.getMessage(), Alert.AlertType.ERROR);
                }
            }
        });
    }

    @FXML
    private void handleBack() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/DossierMedicale/indexDossierMedicale.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) downloadDossierBtn.getScene().getWindow();
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.setTitle("Gestion des Dossiers Médicaux");
            stage.show();
        } catch (IOException e) {
            logError("Error navigating back to index", e);
            showAlert("Erreur", "Impossible de retourner à la liste des dossiers: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void addRapport() {
        try {
            Dialog<RapportMedicale> dialog = new Dialog<>();
            dialog.setTitle("Ajouter un rapport");
            dialog.setHeaderText("Nouveau rapport pour le dossier #" + dossier.getId());
            
            ButtonType saveButtonType = new ButtonType("Enregistrer", ButtonBar.ButtonData.OK_DONE);
            dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);
            
            GridPane grid = new GridPane();
            grid.setHgap(10);
            grid.setVgap(10);
            grid.setPadding(new Insets(20, 150, 10, 10));
            
            TextArea contentArea = new TextArea();
            contentArea.setWrapText(true);
            contentArea.setPrefRowCount(10);
            contentArea.setPromptText("Entrez le contenu du rapport médical...");
            
            Label fileLabel = new Label("Aucun fichier sélectionné");
            
            Button browseButton = new Button("Ajouter un fichier");
            AtomicReference<File> selectedFile = new AtomicReference<>();
            
            browseButton.setOnAction(e -> {
                FileChooser fileChooser = new FileChooser();
                fileChooser.setTitle("Sélectionner un fichier");
                File file = fileChooser.showOpenDialog(dialog.getOwner());
                if (file != null) {
                    selectedFile.set(file);
                    fileLabel.setText("Fichier: " + file.getName());
                }
            });
            
            grid.add(new Label("Contenu:"), 0, 0);
            grid.add(contentArea, 1, 0);
            grid.add(fileLabel, 1, 1);
            grid.add(browseButton, 1, 2);
            
            dialog.getDialogPane().setContent(grid);
            
            Platform.runLater(contentArea::requestFocus);
            
            // Set up validation for the Save button
            Button saveButton = (Button) dialog.getDialogPane().lookupButton(saveButtonType);
            saveButton.setDisable(true);
            
            contentArea.textProperty().addListener((observable, oldValue, newValue) -> {
                saveButton.setDisable(newValue.trim().isEmpty());
            });
            
            dialog.setResultConverter(dialogButton -> {
                if (dialogButton == saveButtonType) {
                    RapportMedicale newRapport = new RapportMedicale();
                    newRapport.setContenu(contentArea.getText());
                    newRapport.setDate_creation(LocalDateTime.now());
                    newRapport.setId_dossier(dossier.getId());
                    
                    // Process file if selected
                    if (selectedFile.get() != null) {
                        try {
                            String savedFilename = saveRapportFile(selectedFile.get());
                            newRapport.setFichier(savedFilename);
                        } catch (Exception ex) {
                            logError("Error saving file", ex);
                            showAlert("Erreur", "Impossible de sauvegarder le fichier: " + ex.getMessage(), Alert.AlertType.ERROR);
                        }
                    }
                    
                    return newRapport;
                }
                return null;
            });
            
            dialog.showAndWait().ifPresent(newRapport -> {
                try {
                    rapportService.create(newRapport);
                    loadRapports(); // Refresh the list
                    showAlert("Succès", "Rapport ajouté avec succès", Alert.AlertType.INFORMATION);
                } catch (Exception e) {
                    logError("Error creating rapport", e);
                    showAlert("Erreur", "Erreur lors de la création: " + e.getMessage(), Alert.AlertType.ERROR);
                }
            });
        } catch (Exception e) {
            logError("Error in add dialog", e);
            showAlert("Erreur", "Erreur lors de l'ouverture du dialogue: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void viewFile(String filePath) {
        try {
            Path path = Paths.get("src/main/resources/fichiers_rapports", filePath);
            if (!Files.exists(path)) {
                showAlert("Erreur", "Le fichier n'existe pas: " + path, Alert.AlertType.ERROR);
                return;
            }
            
            File file = path.toFile();
            Desktop desktop = Desktop.getDesktop();
            desktop.open(file);
        } catch (IOException e) {
            logError("Error opening file", e);
            showAlert("Erreur", "Impossible d'ouvrir le fichier: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void logError(String message, Exception e) {
        System.err.println(message + ": " + e.getMessage());
        e.printStackTrace();
    }
} 