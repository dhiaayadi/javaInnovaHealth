package controller;

import entite.Sponsor;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TableView;
import javafx.stage.Stage;
import service.SponsorService;

import java.net.URL;
import java.util.Optional;
import java.util.ResourceBundle;

public class SponsorTableController implements Initializable {

    @FXML
    private TableView<Sponsor> sponsorTable;

    private OffreController offreController;
    private Stage stage;
    private ObservableList<Sponsor> sponsorsList;

    private final SponsorService sponsorService = new SponsorService();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        chargerSponsors();
    }

    private void chargerSponsors() {
        sponsorsList = FXCollections.observableArrayList(sponsorService.readAll());
        sponsorTable.setItems(sponsorsList);
    }

    public void setOffreController(OffreController offreController) {
        this.offreController = offreController;
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    @FXML
    private void selectionnerSponsor() {
        Sponsor sponsorSelectionne = sponsorTable.getSelectionModel().getSelectedItem();
        if (sponsorSelectionne != null) {
            if (offreController != null) {
                offreController.setSponsorComboValue(sponsorSelectionne);
            }
            stage.close();
        } else {
            afficherAlerte("Aucune sélection", "Veuillez sélectionner un sponsor.", Alert.AlertType.WARNING);
        }
    }

    @FXML
    private void supprimerSponsor() {
        Sponsor sponsorSelectionne = sponsorTable.getSelectionModel().getSelectedItem();
        System.out.println(sponsorSelectionne);
        if (sponsorSelectionne == null) {
            afficherAlerte("Aucune sélection", "Veuillez sélectionner un sponsor à supprimer.", Alert.AlertType.WARNING);
            return;
        }

        // Confirmation avant suppression
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Confirmation de suppression");
        confirmation.setHeaderText(null);
        confirmation.setContentText("Êtes-vous sûr de vouloir supprimer le sponsor " + sponsorSelectionne.getNom() + " ?");

        Optional<ButtonType> result = confirmation.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                boolean supprime = sponsorService.delete(sponsorSelectionne);

                if (supprime) {
                    sponsorsList.remove(sponsorSelectionne); // Retire directement de la liste observable
                    afficherAlerte("Succès", "Sponsor supprimé avec succès.", Alert.AlertType.INFORMATION);
                } else {
                    afficherAlerte("Erreur", "Échec de la suppression du sponsor.", Alert.AlertType.ERROR);
                }
            } catch (Exception e) {
                e.printStackTrace();
                afficherAlerte("Erreur", "Une erreur est survenue lors de la suppression: " + e.getMessage(), Alert.AlertType.ERROR);
            }
        }
    }

    @FXML
    private void fermerFenetre() {
        stage.close();
    }

    private void afficherAlerte(String titre, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(titre);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}