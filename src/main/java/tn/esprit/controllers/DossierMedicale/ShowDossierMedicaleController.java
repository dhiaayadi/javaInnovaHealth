package tn.esprit.controllers.DossierMedicale;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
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

    // Image related methods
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
                noImageLabel.setStyle("-fx-text-fill: #666; -fx-font-size: 14px;");
                imageContainer.getChildren().clear();
                imageContainer.getChildren().add(noImageLabel);
            }
        } catch (Exception e) {
            logError("Error loading default image", e);
            imageView.setImage(null);
        }
    }

    private void loadRapports() {
        try {
            List<RapportMedicale> rapports = rapportService.getByDossierId(dossier.getId());
            rapportsContainer.getChildren().clear();

            if (rapports.isEmpty()) {
                noRapportsLabel.setText("Aucun rapport médical disponible");
                noRapportsLabel.setVisible(true);
            } else {
                noRapportsLabel.setVisible(false);
                rapports.forEach(rapport ->
                        rapportsContainer.getChildren().add(createRapportCard(rapport))
                );
            }
        } catch (Exception e) {
            logError("Error loading medical reports", e);
            showAlert("Erreur", "Impossible de charger les rapports médicaux", Alert.AlertType.ERROR);
        }
    }

    private VBox createRapportCard(RapportMedicale rapport) {
        VBox card = new VBox(10);
        card.getStyleClass().add("report-card");

        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);
        header.setSpacing(10);

        Label dateLabel = new Label(formatDate(rapport.getCreated()));
        dateLabel.getStyleClass().add("report-date");

        Button downloadBtn = new Button();
        downloadBtn.getStyleClass().add("icon-button");
        downloadBtn.setText("telecharger fichier joint");
        downloadBtn.setTooltip(new Tooltip("Télécharger le fichier joint"));

        Button viewBtn = new Button("Voir");
        viewBtn.getStyleClass().add("file-button");
        viewBtn.setOnAction(e -> viewFile(rapport.getFichierJoint()));

        Button editBtn = new Button();
        editBtn.getStyleClass().add("icon-button");
        editBtn.setText(" modifier");

        Button deleteBtn = new Button();
        deleteBtn.getStyleClass().add("icon-button");
        deleteBtn.setText("Supprmier");

        HBox actions = new HBox(5, downloadBtn, viewBtn, editBtn, deleteBtn);
        actions.setAlignment(Pos.CENTER_RIGHT);

        HBox.setHgrow(dateLabel, Priority.ALWAYS);
        header.getChildren().addAll(dateLabel, actions);

        Label diagnosticLabel = new Label(String.format("Diagnostic: %s",
                rapport.getDiagnostic() != null ? rapport.getDiagnostic() : "Non spécifié"));

        Label prescriptionLabel = new Label(String.format("Prescription: %s",
                rapport.getPrescription() != null ? rapport.getPrescription() : "Non spécifié"));

        Label notesLabel = new Label(String.format("Notes: %s",
                rapport.getNotesMedcin() != null ? rapport.getNotesMedcin() : "Aucune note"));

        if (rapport.getFichierJoint() != null && !rapport.getFichierJoint().isEmpty()) {
            Label fileLabel = new Label("Fichier joint: " + Paths.get(rapport.getFichierJoint()).getFileName());
            fileLabel.getStyleClass().add("file-label");
            card.getChildren().addAll(header, diagnosticLabel, prescriptionLabel, notesLabel, fileLabel);
        } else {
            card.getChildren().addAll(header, diagnosticLabel, prescriptionLabel, notesLabel);
        }

        downloadBtn.setOnAction(e -> downloadFile(rapport));
        editBtn.setOnAction(e -> editRapport(rapport));
        deleteBtn.setOnAction(e -> deleteRapport(rapport));

        return card;
    }

    private String formatDate(LocalDateTime date) {
        if (date == null) return "Date inconnue";
        return date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
    }

    private void downloadFile(RapportMedicale rapport) {
        if (rapport.getFichierJoint() == null || rapport.getFichierJoint().isEmpty()) {
            showAlert("Information", "Aucun fichier joint à télécharger", Alert.AlertType.INFORMATION);
            return;
        }

        try {
            Path sourcePath = Paths.get(rapport.getFichierJoint());
            if (!Files.exists(sourcePath)) {
                showAlert("Erreur", "Le fichier joint n'existe plus", Alert.AlertType.ERROR);
                return;
            }

            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Enregistrer le fichier");
            fileChooser.setInitialFileName(sourcePath.getFileName().toString());
            File destination = fileChooser.showSaveDialog(rapportsContainer.getScene().getWindow());

            if (destination != null) {
                Files.copy(sourcePath, destination.toPath(), StandardCopyOption.REPLACE_EXISTING);
                showAlert("Succès", "Fichier téléchargé avec succès", Alert.AlertType.INFORMATION);
            }
        } catch (IOException e) {
            showAlert("Erreur", "Échec du téléchargement: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void editRapport(RapportMedicale rapport) {
        Dialog<RapportMedicale> dialog = new Dialog<>();
        dialog.setTitle("Modifier le rapport médical");
        dialog.setHeaderText("Modifiez les détails du rapport");

        ButtonType saveButtonType = new ButtonType("Enregistrer", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField diagnosticField = new TextField(rapport.getDiagnostic());
        TextArea prescriptionArea = new TextArea(rapport.getPrescription());
        prescriptionArea.setWrapText(true);
        TextArea notesArea = new TextArea(rapport.getNotesMedcin());
        notesArea.setWrapText(true);
        DatePicker datePicker = new DatePicker(rapport.getCreated().toLocalDate());

        Label fileLabel = new Label(rapport.getFichierJoint() != null ?
                Paths.get(rapport.getFichierJoint()).getFileName().toString() : "Aucun fichier joint");
        Button uploadBtn = new Button("Changer le fichier");
        AtomicReference<String> filePath = new AtomicReference<>(rapport.getFichierJoint());

        uploadBtn.setOnAction(e -> {
            FileChooser fileChooser = new FileChooser();
            File file = fileChooser.showOpenDialog(dialog.getDialogPane().getScene().getWindow());
            if (file != null) {
                try {
                    Path targetPath = Paths.get("src/main/resources/images/", file.getName());
                    Files.copy(file.toPath(), targetPath, StandardCopyOption.REPLACE_EXISTING);
                    filePath.set(targetPath.toString());
                    fileLabel.setText(file.getName());
                } catch (IOException ex) {
                    showAlert("Erreur", "Échec du téléversement", Alert.AlertType.ERROR);
                }
            }
        });

        grid.add(new Label("Diagnostic:"), 0, 0);
        grid.add(diagnosticField, 1, 0);
        grid.add(new Label("Prescription:"), 0, 1);
        grid.add(prescriptionArea, 1, 1);
        grid.add(new Label("Notes:"), 0, 2);
        grid.add(notesArea, 1, 2);
        grid.add(new Label("Date:"), 0, 3);
        grid.add(datePicker, 1, 3);
        grid.add(new Label("Fichier joint:"), 0, 4);
        grid.add(uploadBtn, 1, 4);
        grid.add(fileLabel, 1, 5);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                rapport.setDiagnostic(diagnosticField.getText());
                rapport.setPrescription(prescriptionArea.getText());
                rapport.setNotesMedcin(notesArea.getText());
                rapport.setCreated(datePicker.getValue().atStartOfDay());
                rapport.setFichierJoint(filePath.get());
                return rapport;
            }
            return null;
        });

        Optional<RapportMedicale> result = dialog.showAndWait();
        result.ifPresent(updatedRapport -> {
            try {
                rapportService.update(updatedRapport);
                loadRapports();
                showAlert("Succès", "Rapport mis à jour avec succès", Alert.AlertType.INFORMATION);
            } catch (Exception e) {
                showAlert("Erreur", "Échec de la mise à jour", Alert.AlertType.ERROR);
            }
        });
    }

    private void deleteRapport(RapportMedicale rapport) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmation de suppression");
        alert.setHeaderText("Supprimer ce rapport médical ?");
        alert.setContentText("Êtes-vous sûr de vouloir supprimer ce rapport ? Cette action est irréversible.");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                if (rapport.getFichierJoint() != null && !rapport.getFichierJoint().isEmpty()) {
                    Files.deleteIfExists(Paths.get(rapport.getFichierJoint()));
                }

                rapportService.delete(rapport.getId());
                loadRapports();
                showAlert("Succès", "Rapport supprimé avec succès", Alert.AlertType.INFORMATION);
            } catch (IOException e) {
                showAlert("Erreur", "Échec de suppression du fichier joint", Alert.AlertType.ERROR);
            } catch (Exception e) {
                showAlert("Erreur", "Échec de la suppression du rapport", Alert.AlertType.ERROR);
            }
        }
    }

    @FXML
    private void handleBack() {
        ((Stage) addRapportBtn.getScene().getWindow()).close();
    }

    @FXML
    private void addRapport() {
        try {
            Dialog<RapportMedicale> dialog = new Dialog<>();
            dialog.setTitle("Ajouter un nouveau rapport médical");
            dialog.setHeaderText("Remplissez les détails du rapport");

            ButtonType saveButtonType = new ButtonType("Enregistrer", ButtonBar.ButtonData.OK_DONE);
            dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

            GridPane grid = new GridPane();
            grid.setHgap(10);
            grid.setVgap(10);
            grid.setPadding(new Insets(20, 150, 10, 10));

            TextField diagnosticField = new TextField();
            diagnosticField.setPromptText("Diagnostic");
            TextArea prescriptionArea = new TextArea();
            prescriptionArea.setPromptText("Prescription");
            prescriptionArea.setWrapText(true);
            prescriptionArea.setPrefRowCount(3);
            TextArea notesArea = new TextArea();
            notesArea.setPromptText("Notes supplémentaires");
            notesArea.setWrapText(true);
            notesArea.setPrefRowCount(3);
            DatePicker datePicker = new DatePicker();
            datePicker.setValue(LocalDate.now());

            Label fileLabel = new Label("Aucun fichier sélectionné");
            Button uploadBtn = new Button("Joindre un fichier");
            AtomicReference<String> filePath = new AtomicReference<>(null);

            uploadBtn.setOnAction(e -> {
                FileChooser fileChooser = new FileChooser();
                fileChooser.setTitle("Sélectionner un fichier");
                File file = fileChooser.showOpenDialog(dialog.getDialogPane().getScene().getWindow());
                if (file != null) {
                    try {
                        Path targetDir = Paths.get("src/main/resources/images/");
                        if (!Files.exists(targetDir)) {
                            Files.createDirectories(targetDir);
                        }

                        Path targetPath = targetDir.resolve(file.getName());
                        Files.copy(file.toPath(), targetPath, StandardCopyOption.REPLACE_EXISTING);

                        filePath.set(targetPath.toString());
                        fileLabel.setText(file.getName());
                    } catch (IOException ex) {
                        showAlert("Erreur", "Échec du téléchargement du fichier", Alert.AlertType.ERROR);
                    }
                }
            });

            grid.add(new Label("Diagnostic:"), 0, 0);
            grid.add(diagnosticField, 1, 0);
            grid.add(new Label("Prescription:"), 0, 1);
            grid.add(prescriptionArea, 1, 1);
            grid.add(new Label("Notes:"), 0, 2);
            grid.add(notesArea, 1, 2);
            grid.add(new Label("Date:"), 0, 3);
            grid.add(datePicker, 1, 3);
            grid.add(new Label("Fichier joint:"), 0, 4);
            grid.add(uploadBtn, 1, 4);
            grid.add(fileLabel, 1, 5);

            dialog.getDialogPane().setContent(grid);

            Platform.runLater(diagnosticField::requestFocus);

            dialog.setResultConverter(dialogButton -> {
                if (dialogButton == saveButtonType) {
                    // Vérification des champs obligatoires
                    if (diagnosticField.getText() == null || diagnosticField.getText().trim().isEmpty()) {
                        showAlert("Erreur", "Le champ diagnostic est obligatoire", Alert.AlertType.ERROR);
                        return null;
                    }

                    if (prescriptionArea.getText() == null || prescriptionArea.getText().trim().isEmpty()) {
                        showAlert("Erreur", "Le champ prescription est obligatoire", Alert.AlertType.ERROR);
                        return null;
                    }

                    if (notesArea.getText() == null || notesArea.getText().trim().isEmpty()) {
                        showAlert("Erreur", "Le champ notes du médecin est obligatoire", Alert.AlertType.ERROR);
                        return null;
                    }

                    if (datePicker.getValue() == null) {
                        showAlert("Erreur", "La date de création est obligatoire", Alert.AlertType.ERROR);
                        return null;
                    }

                    RapportMedicale rapport = new RapportMedicale();
                    rapport.setDossierMedicaleId(dossier.getId());
                    rapport.setDiagnostic(diagnosticField.getText().trim());
                    rapport.setPrescription(prescriptionArea.getText().trim());
                    rapport.setNotesMedcin(notesArea.getText().trim());
                    rapport.setCreated(datePicker.getValue().atStartOfDay());
                    rapport.setFichierJoint(filePath.get()); // peut être null ou vide, donc pas obligatoire ici
                    return rapport;
                }
                return null;
            });


            Optional<RapportMedicale> result = dialog.showAndWait();

            result.ifPresent(rapport -> {
                try {
                    rapportService.add(rapport);
                    loadRapports();
                    showAlert("Succès", "Rapport médical ajouté avec succès", Alert.AlertType.INFORMATION);
                } catch (Exception e) {
                    showAlert("Erreur", "Échec de l'ajout du rapport médical: " + e.getMessage(), Alert.AlertType.ERROR);
                }
            });

        } catch (Exception e) {
            showAlert("Erreur", "Une erreur est survenue: " + e.getMessage(), Alert.AlertType.ERROR);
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
            File file = new File(filePath);
            if (file.exists()) {
                if (Desktop.isDesktopSupported()) {
                    Desktop.getDesktop().open(file);
                } else {
                    showAlert("Information", "Impossible d'ouvrir le fichier directement", Alert.AlertType.INFORMATION);
                }
            } else {
                showAlert("Erreur", "Le fichier n'existe plus", Alert.AlertType.ERROR);
            }
        } catch (IOException e) {
            showAlert("Erreur", "Erreur lors de l'ouverture du fichier", Alert.AlertType.ERROR);
        }
    }

    private void logError(String message, Exception e) {
        System.err.println(message);
        e.printStackTrace();
    }
}