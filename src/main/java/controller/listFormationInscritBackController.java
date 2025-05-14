package controller;

import entities.InscriptionFormation;
import entities.User;
import javafx.animation.FadeTransition;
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
import services.ServiceInscriptionFormation;
import util.SessionManager;

import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;

public class listFormationInscritBackController implements Initializable {

    @FXML private AnchorPane listFormationInscritBackPane;
    @FXML private VBox vBox;
    @FXML private Pane contentPane;
    @FXML private Button statistiquesBtn;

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
    @FXML private Button statistiquesNavBtn;
    @FXML private VBox statistiquesSubMenu;
    @FXML private Button logoutBtn;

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

    private Button offresBtn;
    private Button sponsorsBtn;
    private Button commandesBtn;
    private Button serviceBtn;
    private Button rendezVousBtn;
    private Button statistiqueBtn;
    private Button formationBtn;
    private Button categorieBtn;
    private Button inscriptionBtn;
    private Button reclamationBtn;

    private VBox inscriptionView; // Store the original inscription view
    private boolean showingInscriptions = true; // Track current view

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        // Initialize sub-menus
        initializeGestionOffreSubMenu();
        initializeGestionRendezVousSubMenu();
        initializeGestionFormationSubMenu();
        initializeGestionReclamationSubMenu();

        // Initialize navigation
        navVisible = true;
        navButtonsContainer.setOpacity(1.0);
        navButtonsContainer.setDisable(false);

        // Store the original inscription view
        inscriptionView = (VBox) contentPane.getChildren().get(0);

        // Load inscription items
        try {
            ServiceInscriptionFormation sif = new ServiceInscriptionFormation();
            List<InscriptionFormation> inscrips = sif.Show();

            for (InscriptionFormation inscrip : inscrips) {
                FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/gui/itemInscritBack.fxml"));
                try {
                    AnchorPane anchorPane = fxmlLoader.load();
                    HBox hBox = (HBox) anchorPane.getChildren().get(0);
                    itemInscritBackController itemController = fxmlLoader.getController();
                    itemController.setData(inscrip);
                    vBox.getChildren().add(hBox);
                } catch (IOException ex) {
                    Logger.getLogger(itemInscritBackController.class.getName()).log(Level.SEVERE, null, ex);
                    showAlert(Alert.AlertType.ERROR, "Erreur", "Impossible de charger un élément d'inscription: " + ex.getMessage());
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Erreur", "Impossible de charger les inscriptions: " + e.getMessage());
        }
    }

    private void initializeGestionOffreSubMenu() {
        offresBtn = new Button("  Offres");
        offresBtn.setPrefHeight(53.0);
        offresBtn.setPrefWidth(460.0);
        offresBtn.getStyleClass().add("nav-btn");
        offresBtn.setOnAction(e -> afficherOffres());

        sponsorsBtn = new Button("  Sponsors");
        sponsorsBtn.setPrefHeight(53.0);
        sponsorsBtn.setPrefWidth(460.0);
        sponsorsBtn.getStyleClass().add("nav-btn");
        sponsorsBtn.setOnAction(e -> afficherSponsors());

        commandesBtn = new Button("  Commandes");
        commandesBtn.setPrefHeight(53.0);
        commandesBtn.setPrefWidth(460.0);
        commandesBtn.getStyleClass().add("nav-btn");
        commandesBtn.setOnAction(e -> afficherCommandes());

        gestionOffreSubMenu.getChildren().addAll(offresBtn, sponsorsBtn, commandesBtn);
    }

    private void initializeGestionRendezVousSubMenu() {
        serviceBtn = new Button("  Service");
        serviceBtn.setPrefHeight(53.0);
        serviceBtn.setPrefWidth(460.0);
        serviceBtn.getStyleClass().add("nav-btn");
        serviceBtn.setOnAction(e -> afficherService());

        rendezVousBtn = new Button("  RendezVous");
        rendezVousBtn.setPrefHeight(53.0);
        rendezVousBtn.setPrefWidth(460.0);
        rendezVousBtn.getStyleClass().add("nav-btn");
        rendezVousBtn.setOnAction(e -> afficherRendezVous());

        statistiqueBtn = new Button("  Statistique");
        statistiqueBtn.setPrefHeight(53.0);
        statistiqueBtn.setPrefWidth(460.0);
        statistiqueBtn.getStyleClass().add("nav-btn");
        statistiqueBtn.setOnAction(e -> afficherStatistique());

        gestionRendezVousSubMenu.getChildren().addAll(serviceBtn, rendezVousBtn, statistiqueBtn);
    }

    private void initializeGestionFormationSubMenu() {
        formationBtn = new Button("  Formation");
        formationBtn.setPrefHeight(53.0);
        formationBtn.setPrefWidth(460.0);
        formationBtn.getStyleClass().add("nav-btn");
        formationBtn.setOnAction(e -> afficherFormation());

        categorieBtn = new Button("  Categorie");
        categorieBtn.setPrefHeight(53.0);
        categorieBtn.setPrefWidth(460.0);
        categorieBtn.getStyleClass().add("nav-btn");
        categorieBtn.setOnAction(e -> afficherCategorie());

        inscriptionBtn = new Button("  Inscription");
        inscriptionBtn.setPrefHeight(53.0);
        inscriptionBtn.setPrefWidth(460.0);
        inscriptionBtn.getStyleClass().add("nav-btn");
        inscriptionBtn.setOnAction(e -> afficherInscription());

        gestionFormationSubMenu.getChildren().addAll(formationBtn, categorieBtn, inscriptionBtn);
    }

    private void initializeGestionReclamationSubMenu() {
        reclamationBtn = new Button("  Reclamation");
        reclamationBtn.setPrefHeight(53.0);
        reclamationBtn.setPrefWidth(460.0);
        reclamationBtn.getStyleClass().add("nav-btn");
        reclamationBtn.setOnAction(e -> afficherReclamation());

        gestionReclamationSubMenu.getChildren().add(reclamationBtn);
    }

    @FXML
    void open_Stat(ActionEvent event) {
        try {
            if (showingInscriptions) {
                // Load statistics view
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/statistiqueEla.fxml"));
                Parent statsView = loader.load();
                // Ensure the statistics view fits the content area
                if (statsView instanceof Region) {
                    ((Region) statsView).setPrefWidth(900.0);
                    ((Region) statsView).setPrefHeight(600.0);
                }
                contentPane.getChildren().clear();
                contentPane.getChildren().add(statsView);
                statistiquesBtn.setText("Retour aux Inscriptions");
                showingInscriptions = false;
            } else {
                // Restore inscription view
                contentPane.getChildren().clear();
                contentPane.getChildren().add(inscriptionView);
                statistiquesBtn.setText("Statistiques");
                showingInscriptions = true;
            }
        } catch (IOException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Erreur", "Impossible de charger les statistiques: " + e.getMessage());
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
            Stage stage = (Stage) statistiquesNavBtn.getScene().getWindow();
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