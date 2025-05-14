package tn.esprit.controllers.reclamation;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import tn.esprit.entities.Reclamation;
import tn.esprit.entities.Reponse;
import tn.esprit.services.ReclamationService;
import tn.esprit.services.ReponseService;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.ResourceBundle;

public class ShowReclamationController implements Initializable {

    @FXML private Label nameLabel;
    @FXML private Label typeLabel;
    @FXML private Label submissionDateLabel;
    @FXML private Label resolutionDateLabel;
    @FXML private Label statusLabel;
    @FXML private TextArea commentaireArea;
    @FXML private VBox imageContainer;
    @FXML private VBox reponsesContainer;
    @FXML private ScrollPane scrollPane;

    private Reclamation reclamation;
    private final ReponseService reponseService = new ReponseService();
    private final ReclamationService reclamationService = new ReclamationService();
    private File selectedImageFile;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        reponsesContainer.setSpacing(15);
        reponsesContainer.setStyle("-fx-padding: 15;");
    }

    public void setReclamation(Reclamation reclamation) {
        this.reclamation = reclamation;
        loadReclamationData();
        loadReponses();
    }

    private void loadReclamationData() {
        nameLabel.setText(reclamation.getName());
        typeLabel.setText("Type: " + reclamation.getType());
        submissionDateLabel.setText("Submitted: " + reclamation.getDateSoumission());
        commentaireArea.setText(reclamation.getCommentaire());

        if (reclamation.getDateResolution() != null) {
            resolutionDateLabel.setText("Resolved: " + reclamation.getDateResolution());
            statusLabel.setText("Status: Resolved");
            statusLabel.setStyle("-fx-text-fill: #4CAF50; -fx-font-weight: bold;");
        } else {
            resolutionDateLabel.setText("Not yet resolved");
            statusLabel.setText("Status: Pending");
            statusLabel.setStyle("-fx-text-fill: #FFA500; -fx-font-weight: bold;");
        }

        if (reclamation.getImage() != null && !reclamation.getImage().isEmpty()) {
            loadImage(reclamation.getImage());
        } else {
            imageContainer.getChildren().clear();
            Label noImageLabel = new Label("No image attached");
            noImageLabel.setStyle("-fx-text-fill: #666; -fx-font-size: 14px;");
            imageContainer.getChildren().add(noImageLabel);
        }
    }

    private void loadImage(String imagePath) {
        try {
            Path fullImagePath = Paths.get("src/main/resources/images/", imagePath);
            if (Files.exists(fullImagePath)) {
                Image image = new Image(fullImagePath.toUri().toString());
                ImageView imageView = new ImageView(image);
                imageView.setPreserveRatio(true);
                imageView.setFitWidth(600);

                imageContainer.getChildren().clear();
                imageContainer.getChildren().add(imageView);
            } else {
                showAlert("Image Not Found", "The image could not be found at: " + fullImagePath, Alert.AlertType.WARNING);
            }
        } catch (Exception e) {
            showAlert("Error", "Failed to load image: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void loadReponses() {
        reponsesContainer.getChildren().clear();
        List<Reponse> reponses = reponseService.getByReclamationId(reclamation.getId());

        if (reponses.isEmpty()) {
            Label noReponsesLabel = new Label("No responses yet");
            noReponsesLabel.setStyle("-fx-text-fill: #666; -fx-font-style: italic;");
            reponsesContainer.getChildren().add(noReponsesLabel);
            return;
        }

        for (Reponse reponse : reponses) {
            reponsesContainer.getChildren().add(createReponseCard(reponse));
        }
    }

    private VBox createReponseCard(Reponse reponse) {
        VBox card = new VBox();
        card.setStyle("-fx-background-color: white; -fx-border-radius: 5; -fx-padding: 15; -fx-spacing: 10;");

        // Header with date
        HBox headerBox = new HBox();
        headerBox.setSpacing(10);

        Label dateLabel = new Label(reponse.getDate().toString());
        dateLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #555;");

        headerBox.getChildren().add(dateLabel);

        // Response content
        TextArea contentArea = new TextArea(reponse.getContenuReponse());
        contentArea.setEditable(false);
        contentArea.setWrapText(true);
        contentArea.setStyle("-fx-background-color: #f9f9f9; -fx-border-color: #eee;");

        // Action buttons
        HBox buttonBox = new HBox(10);
        buttonBox.setStyle("-fx-alignment: center-right;");

        Button editButton = new Button("Edit");
        editButton.setStyle("-fx-background-color: #FFA500; -fx-text-fill: white;");
        editButton.setOnAction(e -> handleEditReponse(reponse));

        Button deleteButton = new Button("Delete");
        deleteButton.setStyle("-fx-background-color: #f44336; -fx-text-fill: white;");
        deleteButton.setOnAction(e -> handleDeleteReponse(reponse));

        buttonBox.getChildren().addAll(editButton, deleteButton);
        card.getChildren().addAll(headerBox, contentArea, buttonBox);

        return card;
    }

    @FXML
    private void handleAddReponse() {
        Dialog<Reponse> dialog = new Dialog<>();
        dialog.setTitle("Ajouter une réponse");

        TextArea responseArea = new TextArea();
        responseArea.setPromptText("Saisissez votre réponse...");
        responseArea.setWrapText(true);

        dialog.getDialogPane().setContent(new VBox(10,
                new Label("Réponse :"),
                responseArea
        ));

        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(buttonType -> {
            if (buttonType == ButtonType.OK) {
                String contenu = responseArea.getText().trim();

                // === Contrôle de saisie ===
                if (contenu.isEmpty()) {
                    showAlert("Erreur", "Le contenu de la réponse ne peut pas être vide.", Alert.AlertType.ERROR);
                    return null;
                }
                if (contenu.length() < 10) {
                    showAlert("Erreur", "Le contenu de la réponse doit contenir au moins 10 caractères.", Alert.AlertType.ERROR);
                    return null;
                }
                if (contenu.length() > 1000) {
                    showAlert("Erreur", "Le contenu de la réponse est trop long (maximum 1000 caractères).", Alert.AlertType.ERROR);
                    return null;
                }

                Reponse reponse = new Reponse();
                reponse.setReclamationId(reclamation.getId());
                reponse.setContenuReponse(contenu);
                return reponse;
            }
            return null;
        });

        dialog.showAndWait().ifPresent(reponse -> {
            reponseService.add(reponse);
            loadReponses();

            // Marquer comme résolu si ce n'est pas déjà fait
            if (reclamation.getDateResolution() == null) {
                reclamation.setDateResolution(java.time.LocalDate.now());
                reclamationService.update(reclamation);
                loadReclamationData(); // Rafraîchir l'affichage
            }
        });
    }


    private void handleEditReponse(Reponse reponse) {
        Dialog<Reponse> dialog = new Dialog<>();
        dialog.setTitle("Modifier la réponse");

        TextArea responseArea = new TextArea(reponse.getContenuReponse());
        responseArea.setWrapText(true);

        dialog.getDialogPane().setContent(new VBox(10,
                new Label("Réponse :"),
                responseArea
        ));

        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(buttonType -> {
            if (buttonType == ButtonType.OK) {
                String contenu = responseArea.getText().trim();

                // === Contrôle de saisie ===
                if (contenu.isEmpty()) {
                    showAlert("Erreur", "Le contenu de la réponse ne peut pas être vide.", Alert.AlertType.ERROR);
                    return null;
                }
                if (contenu.length() < 10) {
                    showAlert("Erreur", "Le contenu de la réponse doit contenir au moins 10 caractères.", Alert.AlertType.ERROR);
                    return null;
                }
                if (contenu.length() > 1000) {
                    showAlert("Erreur", "Le contenu de la réponse est trop long (maximum 1000 caractères).", Alert.AlertType.ERROR);
                    return null;
                }

                reponse.setContenuReponse(contenu);
                return reponse;
            }
            return null;
        });

        dialog.showAndWait().ifPresent(updatedReponse -> {
            reponseService.update(updatedReponse);
            loadReponses();
        });
    }

    private void handleDeleteReponse(Reponse reponse) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirm Delete");
        alert.setHeaderText("Are you sure you want to delete this response?");
        alert.setContentText("This action cannot be undone.");

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                reponseService.delete(reponse.getId());
                loadReponses();

                // If no more responses, mark as pending
                if (reponseService.getByReclamationId(reclamation.getId()).isEmpty()) {
                    reclamation.setDateResolution(null);
                    reclamationService.update(reclamation);
                    loadReclamationData(); // Refresh status
                }
            }
        });
    }

    @FXML
    private void handleMarkAsResolved() {
        if (reclamation.getDateResolution() == null) {
            reclamation.setDateResolution(java.time.LocalDate.now());
            reclamationService.update(reclamation);
            loadReclamationData(); // Refresh UI
        }
    }

    @FXML
    private void handleMarkAsPending() {
        if (reclamation.getDateResolution() != null) {
            reclamation.setDateResolution(null);
            reclamationService.update(reclamation);
            loadReclamationData(); // Refresh UI
        }
    }

    @FXML
    private void handleBack() {
        Stage stage = (Stage) nameLabel.getScene().getWindow();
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