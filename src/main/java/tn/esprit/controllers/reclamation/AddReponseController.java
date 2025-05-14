package tn.esprit.controllers.reclamation;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import tn.esprit.entities.Reponse;
import tn.esprit.entities.Reclamation;
import tn.esprit.services.ReponseService;

public class AddReponseController {

    @FXML private TextArea contenuReponseArea;
    @FXML private Button saveBtn;
    @FXML private Button cancelBtn;
    @FXML private Label reclamationInfoLabel;

    private final ReponseService reponseService = new ReponseService();
    private Reclamation reclamation;

    @FXML
    public void initialize() {
        saveBtn.setOnAction(e -> handleSave());
        cancelBtn.setOnAction(e -> handleCancel());
    }

    public void setReclamation(Reclamation reclamation) {
        this.reclamation = reclamation;
        updateReclamationInfo();
    }

    private void updateReclamationInfo() {
        reclamationInfoLabel.setText("Responding to reclamation #" + reclamation.getId() +
                " - " + reclamation.getType() +
                " (" + reclamation.getName() + ")");
    }

    private void handleSave() {
        try {
            String contenu = contenuReponseArea.getText();

            // === Contrôle de saisie ===
            if (contenu == null || contenu.trim().isEmpty()) {
                showAlert("Erreur", "Le contenu de la réponse ne peut pas être vide", Alert.AlertType.ERROR);
                return;
            }

            if (contenu.trim().length() < 10) {
                showAlert("Erreur", "Le contenu de la réponse doit contenir au moins 10 caractères", Alert.AlertType.ERROR);
                return;
            }

            if (contenu.trim().length() > 1000) { // Limite max optionnelle
                showAlert("Erreur", "Le contenu de la réponse est trop long (max 1000 caractères)", Alert.AlertType.ERROR);
                return;
            }

            // === Création de la réponse ===
            Reponse reponse = new Reponse();
            reponse.setReclamationId(reclamation.getId());
            reponse.setContenuReponse(contenu.trim());

            // === Sauvegarde en base de données ===
            reponseService.add(reponse);

            // === Fermeture de la fenêtre ===
            ((Stage) saveBtn.getScene().getWindow()).close();
        } catch (Exception e) {
            showAlert("Erreur", "Échec de l'enregistrement de la réponse : " + e.getMessage(), Alert.AlertType.ERROR);
            e.printStackTrace();
        }
    }

    private void handleCancel() {
        // Close the current window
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