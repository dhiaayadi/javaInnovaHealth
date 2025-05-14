package controller;

import entities.Categorie;
import entities.User;
import javafx.animation.FadeTransition;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.util.Duration;
import services.ServiceCategorie;
import util.SessionManager;

import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;

public class CategorieManagementController implements Initializable {

    @FXML private AnchorPane gestionCategoriePane;
    @FXML private TextArea txtDescription;
    @FXML private TextField txtTitre;
    @FXML private Button btnAddCategorie;
    @FXML private Button btnClearCategorie;
    @FXML private VBox vBox;
    @FXML private TextField searchField;

    @FXML private VBox navButtonsContainer;
    @FXML private Button dashboardBtn;
    @FXML private VBox dashboardSubMenu;
    @FXML private Button utilisateursBtn;
    @FXML private VBox utilisateursSubMenu;
    @FXML private Button gestionOffreBtn;
    @FXML private VBox gestionOffreSubMenu;
    @FXML private Button gestionRendezVousBtn;
    @FXML private VBox gestionRendezVousSubMenu;
    @FXML private Button gestionFormationBtn;
    @FXML private VBox gestionFormationSubMenu;
    @FXML private Button gestionReclamationBtn;
    @FXML private VBox gestionReclamationSubMenu;
    @FXML private Button statistiquesBtn;
    @FXML private VBox statistiquesSubMenu;
    @FXML private Button logoutBtn;

    @FXML private Button offresBtn;
    @FXML private Button sponsorsBtn;
    @FXML private Button commandesBtn;
    @FXML private Button serviceBtn;
    @FXML private Button rendezVousBtn;
    @FXML private Button statistiqueBtn;
    @FXML private Button formationBtn;
    @FXML private Button categorieBtn;
    @FXML private Button inscriptionBtn;
    @FXML private Button reclamationBtn;

    private User currentUser;
    private Stage primaryStage;

    private boolean navVisible = true;
    private boolean dashboardMenuVisible = false;
    private boolean utilisateursMenuVisible = false;
    private boolean gestionOffreMenuVisible = false;
    private boolean gestionRendezVousMenuVisible = false;
    private boolean gestionFormationMenuVisible = false;
    private boolean gestionReclamationMenuVisible = false;
    private boolean statistiquesMenuVisible = false;

    private ServiceCategorie serviceCategorie = new ServiceCategorie();
    private List<Categorie> allCategories;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        // Initialize category list
        loadCategoriesList();
        setupRechercheDynamique();
        // Initialize navigation
        navVisible = true;
        navButtonsContainer.setOpacity(1.0);
        navButtonsContainer.setDisable(false);

        // Initialize sub-menus visibility
        dashboardSubMenu.setVisible(false);
        dashboardSubMenu.setManaged(false);
        utilisateursSubMenu.setVisible(false);
        utilisateursSubMenu.setManaged(false);
        gestionOffreSubMenu.setVisible(false);
        gestionOffreSubMenu.setManaged(false);
        gestionRendezVousSubMenu.setVisible(false);
        gestionRendezVousSubMenu.setManaged(false);
        gestionFormationSubMenu.setVisible(false);
        gestionFormationSubMenu.setManaged(false);
        gestionReclamationSubMenu.setVisible(false);
        gestionReclamationSubMenu.setManaged(false);
        statistiquesSubMenu.setVisible(false);
        statistiquesSubMenu.setManaged(false);
    }

    public void loadCategoriesList() {
        try {
            allCategories = serviceCategorie.Show();
            displayCategories(allCategories);
        } catch (Exception e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Erreur", "Impossible de charger la liste des catégories: " + e.getMessage());
        }
    }

    private void displayCategories(List<Categorie> categories) {
        vBox.getChildren().clear(); // Clear existing items

        for (Categorie categorie : categories) {
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/gui/itemCategorie.fxml"));
            try {
                AnchorPane anchorPane = fxmlLoader.load();
                HBox hBox = (HBox) anchorPane.getChildren().get(0);
                itemCategorieController itemController = fxmlLoader.getController();
                itemController.setCategorieManagementController(this);
                itemController.setData(categorie);
                vBox.getChildren().add(hBox);
            } catch (IOException ex) {
                Logger.getLogger(itemCategorieController.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
    }

    private void setupRechercheDynamique() {
        searchField.textProperty().addListener(new ChangeListener<String>() {
            @Override
            public void changed(ObservableValue<? extends String> observable, String oldValue, String newValue) {
                filterCategories(newValue);
            }
        });
    }

    private void filterCategories(String searchText) {
        if (searchText == null || searchText.trim().isEmpty()) {
            displayCategories(allCategories);
        } else {
            String lowerCaseFilter = searchText.toLowerCase();
            List<Categorie> filteredCategories = allCategories.stream()
                    .filter(categorie ->
                            categorie.getNom().toLowerCase().contains(lowerCaseFilter) ||
                                    categorie.getDescription().toLowerCase().contains(lowerCaseFilter))
                    .collect(Collectors.toList());
            displayCategories(filteredCategories);
        }
    }

    @FXML
    void AjoutCategorie(ActionEvent event) {
        if (txtTitre.getText().isEmpty() || txtDescription.getText().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Information manquante",
                    "Vous devez remplir tous les détails concernant votre Catégorie.");
        } else {
            boolean success = addCategorie();
            if (success) {
                showAlert(Alert.AlertType.CONFIRMATION, "Ajouté avec succès",
                        "Votre Catégorie a été ajoutée avec succès.");
                clearFieldCategorie();
                loadCategoriesList(); // Refresh the list
            }
        }
    }

    @FXML
    void clearFieldCategorie() {
        txtTitre.clear();
        txtDescription.clear();
    }

    private boolean addCategorie() {
        try {
            String titre = txtTitre.getText();
            String description = txtDescription.getText();

            Categorie categ = new Categorie(titre, description);
            serviceCategorie.ajouter(categ);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Erreur",
                    "Une erreur est survenue lors de l'ajout de la catégorie.");
            return false;
        }
    }

    public void setUser(User currentUser) {
        this.currentUser = currentUser;
    }

    public void setPrimaryStage(Stage primaryStage) {
        this.primaryStage = primaryStage;
    }

    @FXML
    private void toggleNavigation() {
        navVisible = !navVisible;
        FadeTransition fade = new FadeTransition(Duration.millis(300), navButtonsContainer);
        fade.setFromValue(navVisible ? 0 : 1);
        fade.setToValue(navVisible ? 1 : 0);
        navButtonsContainer.setDisable(!navVisible);
        fade.play();
    }

    @FXML
    private void toggleDashboardMenu() {
        dashboardMenuVisible = !dashboardMenuVisible;
        dashboardSubMenu.setVisible(dashboardMenuVisible);
        dashboardSubMenu.setManaged(dashboardMenuVisible);
        closeOtherMenus("dashboard");
        applyFade(dashboardSubMenu, dashboardMenuVisible);
    }

    @FXML
    private void toggleUtilisateursMenu() {
        utilisateursMenuVisible = !utilisateursMenuVisible;
        utilisateursSubMenu.setVisible(utilisateursMenuVisible);
        utilisateursSubMenu.setManaged(utilisateursMenuVisible);
        closeOtherMenus("utilisateurs");
        applyFade(utilisateursSubMenu, utilisateursMenuVisible);
    }

    @FXML
    private void toggleGestionOffreMenu() {
        gestionOffreMenuVisible = !gestionOffreMenuVisible;
        gestionOffreSubMenu.setVisible(gestionOffreMenuVisible);
        gestionOffreSubMenu.setManaged(gestionOffreMenuVisible);
        closeOtherMenus("gestionOffre");
        applyFade(gestionOffreSubMenu, gestionOffreMenuVisible);
    }

    @FXML
    private void toggleGestionRendezVousMenu() {
        gestionRendezVousMenuVisible = !gestionRendezVousMenuVisible;
        gestionRendezVousSubMenu.setVisible(gestionRendezVousMenuVisible);
        gestionRendezVousSubMenu.setManaged(gestionRendezVousMenuVisible);
        closeOtherMenus("gestionRendezVous");
        applyFade(gestionRendezVousSubMenu, gestionRendezVousMenuVisible);
    }

    @FXML
    private void toggleGestionFormationMenu() {
        gestionFormationMenuVisible = !gestionFormationMenuVisible;
        gestionFormationSubMenu.setVisible(gestionFormationMenuVisible);
        gestionFormationSubMenu.setManaged(gestionFormationMenuVisible);
        closeOtherMenus("gestionFormation");
        applyFade(gestionFormationSubMenu, gestionFormationMenuVisible);
    }

    @FXML
    private void toggleGestionReclamationMenu() {
        gestionReclamationMenuVisible = !gestionReclamationMenuVisible;
        gestionReclamationSubMenu.setVisible(gestionReclamationMenuVisible);
        gestionReclamationSubMenu.setManaged(gestionReclamationMenuVisible);
        closeOtherMenus("gestionReclamation");
        applyFade(gestionReclamationSubMenu, gestionReclamationMenuVisible);
    }

    @FXML
    private void toggleStatistiquesMenu() {
        statistiquesMenuVisible = !statistiquesMenuVisible;
        statistiquesSubMenu.setVisible(statistiquesMenuVisible);
        statistiquesSubMenu.setManaged(statistiquesMenuVisible);
        closeOtherMenus("statistiques");
        applyFade(statistiquesSubMenu, statistiquesMenuVisible);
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
    }

    private void applyFade(VBox menu, boolean isVisible) {
        FadeTransition fade = new FadeTransition(Duration.millis(300), menu);
        fade.setFromValue(isVisible ? 0 : 1);
        fade.setToValue(isVisible ? 1 : 0);
        fade.play();
    }

    @FXML
    public void handleLogout() {
        SessionManager.clearSession();
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/login.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) logoutBtn.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Connexion");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Erreur", "Impossible de naviguer vers la connexion: " + e.getMessage());
        }
    }

    @FXML
    public void afficherAdminDashboard() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/main_dashboard.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) dashboardBtn.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Tableau de Bord Admin");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Erreur", "Impossible de naviguer vers le dashboard: " + e.getMessage());
        }
    }

    @FXML
    public void openGestionUtilisateurs() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/gestion_utilisateurs.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) utilisateursBtn.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Gestion des Utilisateurs");
            stage.show();
        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "Erreur", "Impossible de charger la page de gestion des utilisateurs: " + e.getMessage());
        }
    }

    @FXML
    public void afficherOffres() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/offre_ajout.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) gestionOffreBtn.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Gestion des Offres");
            stage.show();
        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "Erreur", "Impossible de charger la page des offres: " + e.getMessage());
        }
    }

    @FXML
    public void afficherSponsors() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/ajouter_sponsor.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) gestionOffreBtn.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Gestion des Sponsors");
            stage.show();
        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "Erreur", "Impossible de charger la page des sponsors: " + e.getMessage());
        }
    }

    @FXML
    public void afficherCommandes() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/ListeCommande.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) gestionOffreBtn.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Liste des Commandes");
            stage.show();
        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "Erreur", "Impossible de charger la page des commandes: " + e.getMessage());
        }
    }

    @FXML
    public void afficherService() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Service.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) gestionRendezVousBtn.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Gestion des Services");
            stage.show();
        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "Erreur", "Impossible de charger la page des services: " + e.getMessage());
        }
    }

    @FXML
    public void afficherRendezVous() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/RendezVousList.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) gestionRendezVousBtn.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Gestion des Rendez-vous");
            stage.show();
        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "Erreur", "Impossible de charger la page des rendez-vous: " + e.getMessage());
        }
    }

    @FXML
    public void afficherStatistique() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/statistiques.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) gestionRendezVousBtn.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Statistiques");
            stage.show();
        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "Erreur", "Impossible de charger la page des statistiques: " + e.getMessage());
        }
    }

    @FXML
    public void afficherFormation() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/gui/formationManagement.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) gestionFormationBtn.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Gestion des Formations");
            stage.show();
        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "Erreur", "Impossible de charger la page des formations: " + e.getMessage());
        }
    }

    @FXML
    public void afficherCategorie() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/gui/categorieManagement.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) gestionFormationBtn.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Gestion des Catégories");
            stage.show();
        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "Erreur", "Impossible de charger la page des catégories: " + e.getMessage());
        }
    }

    @FXML
    public void afficherInscription() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/gui/listFormationInscritBack.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) gestionFormationBtn.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Gestion des Inscriptions");
            stage.show();
        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "Erreur", "Impossible de charger la page des inscriptions: " + e.getMessage());
        }
    }

    @FXML
    public void afficherReclamation() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Reclamation/IndexReclamation.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) gestionReclamationBtn.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Gestion des Réclamations");
            stage.show();
        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "Erreur", "Impossible de charger la page des réclamations: " + e.getMessage());
        }
    }

    @FXML
    public void afficherStatistiques() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/statistique.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) statistiquesBtn.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Statistiques");
            stage.show();
        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "Erreur", "Impossible de charger la page des statistiques: " + e.getMessage());
        }
    }

    private void showAlert(Alert.AlertType alertType, String title, String content) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}