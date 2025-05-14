package controller;

import entities.RendezVous;
import javafx.animation.FadeTransition;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;
import services.RendezVousService;

import java.io.IOException;
import java.sql.Timestamp;

public class RendezVousListController {

    @FXML private TableView<RendezVous> rendezVousTable;
    @FXML private TableColumn<RendezVous, Integer> idColumn;
    @FXML private TableColumn<RendezVous, Integer> servicesIdColumn;
    @FXML private TableColumn<RendezVous, String> nomClientColumn;
    @FXML private TableColumn<RendezVous, String> titleColumn;
    @FXML private TableColumn<RendezVous, String> lieuColumn;
    @FXML private TableColumn<RendezVous, String> adresseColumn;
    @FXML private TableColumn<RendezVous, Timestamp> startColumn;
    @FXML private TableColumn<RendezVous, Timestamp> endColumn;
    @FXML private TableColumn<RendezVous, String> telephoneColumn;
    @FXML private TableColumn<RendezVous, Void> actionColumn;
    @FXML private TextField searchField;

    @FXML private Button dashboardBtn;
    @FXML private Button utilisateursBtn;
    @FXML private Button gestionOffreBtn;
    @FXML private Button gestionRendezVousBtn;
    @FXML private Button gestionFormationBtn;
    @FXML private Button gestionReclamationBtn;
    @FXML private Button statistiquesBtn;
    @FXML private Button servicesBtn;
    @FXML private Button logoutBtn;

    @FXML private VBox navButtonsContainer;
    @FXML private VBox dashboardSubMenu;
    @FXML private VBox utilisateursSubMenu;
    @FXML private VBox gestionOffreSubMenu;
    @FXML private VBox gestionRendezVousSubMenu;
    @FXML private VBox gestionFormationSubMenu;
    @FXML private VBox gestionReclamationSubMenu;
    @FXML private VBox statistiquesSubMenu;
    @FXML private VBox servicesSubMenu;

    private final RendezVousService rendezVousService = new RendezVousService();
    private ObservableList<RendezVous> rendezVousList;
    private boolean navVisible = true;
    private boolean dashboardMenuVisible = false;
    private boolean utilisateursMenuVisible = false;
    private boolean gestionOffreMenuVisible = false;
    private boolean gestionRendezVousMenuVisible = false;
    private boolean gestionFormationMenuVisible = false;
    private boolean gestionReclamationMenuVisible = false;
    private boolean statistiquesMenuVisible = false;
    private boolean servicesMenuVisible = false;

    @FXML
    public void initialize() {
        setupTableColumns();
        loadRendezVousData();
        setupSearchField();
        navVisible = true;
        navButtonsContainer.setOpacity(1.0);
        navButtonsContainer.setDisable(false);
    }

    private void setupTableColumns() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        servicesIdColumn.setCellValueFactory(new PropertyValueFactory<>("servicesId"));
        nomClientColumn.setCellValueFactory(new PropertyValueFactory<>("nomClient"));
        titleColumn.setCellValueFactory(new PropertyValueFactory<>("title"));
        lieuColumn.setCellValueFactory(new PropertyValueFactory<>("lieu"));
        adresseColumn.setCellValueFactory(new PropertyValueFactory<>("adresse"));
        startColumn.setCellValueFactory(new PropertyValueFactory<>("start"));
        endColumn.setCellValueFactory(new PropertyValueFactory<>("end"));
        telephoneColumn.setCellValueFactory(new PropertyValueFactory<>("telephone"));

        setupActionColumn();
    }

    private void setupActionColumn() {
        actionColumn.setCellFactory(param -> new TableCell<>() {
            private final Button deleteBtn = new Button("Supprimer");

            {
                deleteBtn.getStyleClass().add("delete-btn");
                deleteBtn.setOnAction(event -> {
                    RendezVous rv = getTableView().getItems().get(getIndex());
                    handleDeleteRendezVous(rv);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(deleteBtn);
                }
            }
        });
    }

    private void loadRendezVousData() {
        rendezVousList = FXCollections.observableArrayList(rendezVousService.readAll());
        rendezVousTable.setItems(rendezVousList);
    }

    private void setupSearchField() {
        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            filterRendezVous(newValue);
        });
    }

    private void filterRendezVous(String searchText) {
        if (searchText == null || searchText.trim().isEmpty()) {
            rendezVousTable.setItems(rendezVousList);
        } else {
            ObservableList<RendezVous> filteredList = FXCollections.observableArrayList();
            String lowerCaseFilter = searchText.toLowerCase();

            for (RendezVous rv : rendezVousList) {
                if ((rv.getNomClient() != null && rv.getNomClient().toLowerCase().contains(lowerCaseFilter)) ||
                        (rv.getTitle() != null && rv.getTitle().toLowerCase().contains(lowerCaseFilter))) {
                    filteredList.add(rv);
                }
            }
            rendezVousTable.setItems(filteredList);
        }
    }

    private void handleDeleteRendezVous(RendezVous rv) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmation de suppression");
        alert.setHeaderText(null);
        alert.setContentText("Êtes-vous sûr de vouloir supprimer ce rendez-vous?");

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                if (rendezVousService.delete(rv)) {
                    loadRendezVousData();
                    showAlert("Succès", "Rendez-vous supprimé avec succès");
                } else {
                    showAlert("Erreur", "Échec de la suppression du rendez-vous");
                }
            }
        });
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML
    private void toggleNavigation() {
        navVisible = !navVisible;
        if (navButtonsContainer != null) {
            FadeTransition fade = new FadeTransition(Duration.millis(300), navButtonsContainer);
            fade.setFromValue(navVisible ? 0 : 1);
            fade.setToValue(navVisible ? 1 : 0);
            navButtonsContainer.setDisable(!navVisible);
            fade.play();
        }
    }

    @FXML
    private void toggleDashboardMenu() {
        dashboardMenuVisible = !dashboardMenuVisible;
        dashboardSubMenu.setVisible(dashboardMenuVisible);
        dashboardSubMenu.setManaged(dashboardMenuVisible);
        closeOtherMenus("dashboard");
        FadeTransition fade = new FadeTransition(Duration.millis(300), dashboardSubMenu);
        fade.setFromValue(dashboardMenuVisible ? 0 : 1);
        fade.setToValue(dashboardMenuVisible ? 1 : 0);
        fade.play();
    }

    @FXML
    private void afficherAdminDashboard() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/main_dashboard.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) dashboardBtn.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Admin Dashboard");
            stage.show();
        } catch (IOException e) {
            showAlert("Erreur", "Erreur lors de l'ouverture de l'admin dashboard: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void toggleUtilisateursMenu() {
        utilisateursMenuVisible = !utilisateursMenuVisible;
        utilisateursSubMenu.setVisible(utilisateursMenuVisible);
        utilisateursSubMenu.setManaged(utilisateursMenuVisible);
        closeOtherMenus("utilisateurs");
        FadeTransition fade = new FadeTransition(Duration.millis(300), utilisateursSubMenu);
        fade.setFromValue(utilisateursMenuVisible ? 0 : 1);
        fade.setToValue(utilisateursMenuVisible ? 1 : 0);
        fade.play();
    }

    @FXML
    private void openGestionUtilisateurs() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/gestion_utilisateurs.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) utilisateursBtn.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Gestion des Utilisateurs");
            stage.show();
        } catch (IOException e) {
            showAlert("Erreur", "Erreur lors de l'ouverture de la gestion des utilisateurs: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void toggleGestionOffreMenu() {
        gestionOffreMenuVisible = !gestionOffreMenuVisible;
        gestionOffreSubMenu.setVisible(gestionOffreMenuVisible);
        gestionOffreSubMenu.setManaged(gestionOffreMenuVisible);
        closeOtherMenus("gestionOffre");
        FadeTransition fade = new FadeTransition(Duration.millis(300), gestionOffreSubMenu);
        fade.setFromValue(gestionOffreMenuVisible ? 0 : 1);
        fade.setToValue(gestionOffreMenuVisible ? 1 : 0);
        fade.play();
    }

    @FXML
    private void showOffres() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/offre_ajout.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) gestionOffreBtn.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Gestion des Offres");
            stage.show();
        } catch (IOException e) {
            showAlert("Erreur", "Erreur lors de l'ouverture des offres: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void showSponsors() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/ajouter_sponsor.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) gestionOffreBtn.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Gestion des Sponsors");
            stage.show();
        } catch (IOException e) {
            showAlert("Erreur", "Erreur lors de l'ouverture des sponsors: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void showCommandes() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/ListeCommande.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) gestionOffreBtn.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Gestion des Commandes");
            stage.show();
        } catch (IOException e) {
            showAlert("Erreur", "Erreur lors de l'ouverture des commandes: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void toggleGestionRendezVousMenu() {
        gestionRendezVousMenuVisible = !gestionRendezVousMenuVisible;
        gestionRendezVousSubMenu.setVisible(gestionRendezVousMenuVisible);
        gestionRendezVousSubMenu.setManaged(gestionRendezVousMenuVisible);
        closeOtherMenus("gestionRendezVous");
        FadeTransition fade = new FadeTransition(Duration.millis(300), gestionRendezVousSubMenu);
        fade.setFromValue(gestionRendezVousMenuVisible ? 0 : 1);
        fade.setToValue(gestionRendezVousMenuVisible ? 1 : 0);
        fade.play();
    }

    @FXML
    private void showRendezVousList() {
        System.out.println("Vue de la liste des rendez-vous déjà active.");
    }

    @FXML
    private void handleServicesButton() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Service.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) servicesBtn.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Gestion des Services");
            stage.show();
        } catch (IOException e) {
            showAlert("Erreur", "Erreur lors de l'ouverture des services: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void toggleGestionFormationMenu() {
        gestionFormationMenuVisible = !gestionFormationMenuVisible;
        gestionFormationSubMenu.setVisible(gestionFormationMenuVisible);
        gestionFormationSubMenu.setManaged(gestionFormationMenuVisible);
        closeOtherMenus("gestionFormation");
        FadeTransition fade = new FadeTransition(Duration.millis(300), gestionFormationSubMenu);
        fade.setFromValue(gestionFormationMenuVisible ? 0 : 1);
        fade.setToValue(gestionFormationMenuVisible ? 1 : 0);
        fade.play();
    }

    @FXML
    private void showFormation() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/gui/FormationManagement.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) gestionFormationBtn.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Gestion des Formations");
            stage.show();
        } catch (IOException e) {
            showAlert("Erreur", "Erreur lors de l'ouverture des formations: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void showCategorie() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/gui/categorieManagement.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) gestionFormationBtn.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Gestion des Catégories");
            stage.show();
        } catch (IOException e) {
            showAlert("Erreur", "Erreur lors de l'ouverture des catégories: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void showInscription() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/gui/listFormationInscritBack.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) gestionFormationBtn.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Gestion des Inscriptions");
            stage.show();
        } catch (IOException e) {
            showAlert("Erreur", "Erreur lors de l'ouverture des inscriptions: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void toggleGestionReclamationMenu() {
        gestionReclamationMenuVisible = !gestionReclamationMenuVisible;
        gestionReclamationSubMenu.setVisible(gestionReclamationMenuVisible);
        gestionReclamationSubMenu.setManaged(gestionReclamationMenuVisible);
        closeOtherMenus("gestionReclamation");
        FadeTransition fade = new FadeTransition(Duration.millis(300), gestionReclamationSubMenu);
        fade.setFromValue(gestionReclamationMenuVisible ? 0 : 1);
        fade.setToValue(gestionReclamationMenuVisible ? 1 : 0);
        fade.play();
    }

    @FXML
    private void handleReclamations() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Reclamation/IndexReclamation.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) gestionReclamationBtn.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Gestion des Réclamations");
            stage.show();
        } catch (IOException e) {
            showAlert("Erreur", "Erreur lors de l'ouverture des réclamations: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void toggleStatistiquesMenu() {
        statistiquesMenuVisible = !statistiquesMenuVisible;
        statistiquesSubMenu.setVisible(statistiquesMenuVisible);
        statistiquesSubMenu.setManaged(statistiquesMenuVisible);
        closeOtherMenus("statistiques");
        FadeTransition fade = new FadeTransition(Duration.millis(300), statistiquesSubMenu);
        fade.setFromValue(statistiquesMenuVisible ? 0 : 1);
        fade.setToValue(statistiquesMenuVisible ? 1 : 0);
        fade.play();
    }

    @FXML
    private void afficherStatistiques() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/statistiques.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) statistiquesBtn.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Statistiques");
            stage.show();
        } catch (IOException e) {
            showAlert("Erreur", "Erreur lors de l'ouverture des statistiques: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void toggleServicesMenu() {
        servicesMenuVisible = !servicesMenuVisible;
        servicesSubMenu.setVisible(servicesMenuVisible);
        servicesSubMenu.setManaged(servicesMenuVisible);
        closeOtherMenus("services");
        FadeTransition fade = new FadeTransition(Duration.millis(300), servicesSubMenu);
        fade.setFromValue(servicesMenuVisible ? 0 : 1);
        fade.setToValue(servicesMenuVisible ? 1 : 0);
        fade.play();
    }

    @FXML
    private void handleLogout() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/login.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) logoutBtn.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Login");
            stage.show();
        } catch (IOException e) {
            showAlert("Erreur", "Erreur lors de la déconnexion: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void closeOtherMenus(String currentMenu) {
        if (!currentMenu.equals("dashboard")) {
            dashboardMenuVisible = false;
            dashboardSubMenu.setVisible(false);
            dashboardSubMenu.setManaged(false);
        }
        if (!currentMenu.equals("utilisateurs")) {
            utilisateursMenuVisible = false;
            utilisateursSubMenu.setVisible(false);
            utilisateursSubMenu.setManaged(false);
        }
        if (!currentMenu.equals("gestionOffre")) {
            gestionOffreMenuVisible = false;
            gestionOffreSubMenu.setVisible(false);
            gestionOffreSubMenu.setManaged(false);
        }
        if (!currentMenu.equals("gestionRendezVous")) {
            gestionRendezVousMenuVisible = false;
            gestionRendezVousSubMenu.setVisible(false);
            gestionRendezVousSubMenu.setManaged(false);
        }
        if (!currentMenu.equals("gestionFormation")) {
            gestionFormationMenuVisible = false;
            gestionFormationSubMenu.setVisible(false);
            gestionFormationSubMenu.setManaged(false);
        }
        if (!currentMenu.equals("gestionReclamation")) {
            gestionReclamationMenuVisible = false;
            gestionReclamationSubMenu.setVisible(false);
            gestionReclamationSubMenu.setManaged(false);
        }
        if (!currentMenu.equals("statistiques")) {
            statistiquesMenuVisible = false;
            statistiquesSubMenu.setVisible(false);
            statistiquesSubMenu.setManaged(false);
        }
        if (!currentMenu.equals("services")) {
            servicesMenuVisible = false;
            servicesSubMenu.setVisible(false);
            servicesSubMenu.setManaged(false);
        }
    }

    public void setPrimaryStage(Stage primaryStage) {
    }
}