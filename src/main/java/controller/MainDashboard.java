package controller;

import javafx.animation.FadeTransition;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import javafx.util.Duration;
import tn.esprit.controllers.reclamation.ReclamationIndexController;
import util.SessionManager;

import java.io.IOException;
import java.net.URL;

public class MainDashboard {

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

    private Button offresBtn;
    private Button sponsorsBtn;
    private Button commandesBtn;

    private Button RendezVousBtn;
    private Button ServiceBtn;
    private Button StatistiqueBtn;

    private Button FormationBtn;
    private Button CategorieBtn;
    private Button InscriptionBtn;

    private Button ReclamationBtn;

    @FXML private Button statistiquesBtn;
    @FXML private VBox statistiquesSubMenu;
    @FXML private Button logoutBtn;
    @FXML private AnchorPane contentPane;

    private boolean navVisible = true;
    private boolean dashboardMenuVisible = false;
    private boolean utilisateursMenuVisible = false;
    private boolean gestionOffreMenuVisible = false;
    private boolean statistiquesMenuVisible = false;
    private boolean GestionRendezVousMenuVisible = false;
    private boolean gestionFormationMenuVisible = false;
    private boolean gestionReclamationMenuVisible = false;
    private Stage primaryStage;

    public void setPrimaryStage(Stage primaryStage) {
        this.primaryStage = primaryStage;
    }

    @FXML
    public void initialize() {
        initializeGestionOffreSubMenu();
        initializeGestionRendezVousSubMenu();
        initializeGestionFormationSubMenu();
        initializeGestionReclamationSubMenu();

        afficherAdminDashboard();
        navVisible = true;
        navButtonsContainer.setOpacity(1.0);
        navButtonsContainer.setDisable(false);
    }

    private void initializeGestionOffreSubMenu() {
        offresBtn = new Button("  Offres");
        offresBtn.setPrefHeight(53.0);
        offresBtn.setPrefWidth(460.0);
        offresBtn.getStyleClass().add("nav-btn");
        offresBtn.setOnAction(this::afficherOffres);

        sponsorsBtn = new Button("  Sponsors");
        sponsorsBtn.setPrefHeight(53.0);
        sponsorsBtn.setPrefWidth(460.0);
        sponsorsBtn.getStyleClass().add("nav-btn");
        sponsorsBtn.setOnAction(this::afficherSponsors);

        commandesBtn = new Button("  Commandes");
        commandesBtn.setPrefHeight(53.0);
        commandesBtn.setPrefWidth(460.0);
        commandesBtn.getStyleClass().add("nav-btn");
        commandesBtn.setOnAction(this::afficherCommandes);

        gestionOffreSubMenu.getChildren().addAll(offresBtn, sponsorsBtn, commandesBtn);
    }

    private void initializeGestionRendezVousSubMenu() {
        ServiceBtn = new Button("  Service");
        ServiceBtn.setPrefHeight(53.0);
        ServiceBtn.setPrefWidth(460.0);
        ServiceBtn.getStyleClass().add("nav-btn");
        ServiceBtn.setOnAction(this::afficherService);

        RendezVousBtn = new Button("RendezVous");
        RendezVousBtn.setPrefHeight(53.0);
        RendezVousBtn.setPrefWidth(460.0);
        RendezVousBtn.getStyleClass().add("nav-btn");
        RendezVousBtn.setOnAction(this::afficherRendezVous);

        StatistiqueBtn = new Button("Statistique");
        StatistiqueBtn.setPrefHeight(53.0);
        StatistiqueBtn.setPrefWidth(460.0);
        StatistiqueBtn.getStyleClass().add("nav-btn");
        StatistiqueBtn.setOnAction(this::afficherStatistique);

        gestionRendezVousSubMenu.getChildren().addAll(ServiceBtn, RendezVousBtn, StatistiqueBtn);
    }

    private void initializeGestionFormationSubMenu() {
        FormationBtn = new Button("  Formation");
        FormationBtn.setPrefHeight(53.0);
        FormationBtn.setPrefWidth(460.0);
        FormationBtn.getStyleClass().add("nav-btn");
        FormationBtn.setOnAction(this::afficherFormation);

        CategorieBtn = new Button("Categorie");
        CategorieBtn.setPrefHeight(53.0);
        CategorieBtn.setPrefWidth(460.0);
        CategorieBtn.getStyleClass().add("nav-btn");
        CategorieBtn.setOnAction(this::afficherCategorie);

        InscriptionBtn = new Button("Inscription");
        InscriptionBtn.setPrefHeight(53.0);
        InscriptionBtn.setPrefWidth(460.0);
        InscriptionBtn.getStyleClass().add("nav-btn");
        InscriptionBtn.setOnAction(this::afficherInscription);

        gestionFormationSubMenu.getChildren().addAll(FormationBtn, CategorieBtn, InscriptionBtn);
    }

    private void initializeGestionReclamationSubMenu() {
        ReclamationBtn = new Button("Reclamation");
        ReclamationBtn.setPrefHeight(53.0);
        ReclamationBtn.setPrefWidth(460.0);
        ReclamationBtn.getStyleClass().add("nav-btn");
        ReclamationBtn.setOnAction(this::afficherReclamation);

        gestionReclamationSubMenu.getChildren().addAll(ReclamationBtn);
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
    private void toggleGestionFormationMenu() {
        gestionFormationMenuVisible = !gestionFormationMenuVisible;
        gestionFormationSubMenu.setVisible(gestionFormationMenuVisible);
        gestionFormationSubMenu.setManaged(gestionFormationMenuVisible);
        closeOtherMenus("gestionFormation");
        applyFade(gestionFormationSubMenu, gestionFormationMenuVisible);
    }

    @FXML
    private void toggleGestionRendezVousMenu() {
        GestionRendezVousMenuVisible = !GestionRendezVousMenuVisible;
        gestionRendezVousSubMenu.setVisible(GestionRendezVousMenuVisible);
        gestionRendezVousSubMenu.setManaged(GestionRendezVousMenuVisible);
        closeOtherMenus("gestionRendezVous");
        applyFade(gestionRendezVousSubMenu, GestionRendezVousMenuVisible);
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
            GestionRendezVousMenuVisible = false;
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
            if (primaryStage != null) {
                primaryStage.getScene().setRoot(root);
                primaryStage.setTitle("Connexion");
            } else {
                showAlert(Alert.AlertType.ERROR, "Erreur", "Stage principal non défini.");
            }
        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "Erreur", "Impossible de charger la page de connexion: " + e.getMessage());
        }
    }

    // Dashboard Sub-Menu Actions
    @FXML
    public void afficherAdminDashboard() {
        loadContent("/admin_dashboard.fxml", "Tableau de Bord Admin");
    }

    // Utilisateurs Sub-Menu Actions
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

    // Gestion Offre Sub-Menu Actions
    @FXML
    public void afficherOffres(ActionEvent actionEvent) {
        try {
            URL fxmlUrl = getClass().getResource("/offre_ajout.fxml");
            if (fxmlUrl == null) {
                throw new IOException("Fichier FXML introuvable");
            }

            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent root = loader.load();

            if (primaryStage == null) {
                primaryStage = (Stage) ((Node) actionEvent.getSource()).getScene().getWindow();
            }

            OffreController controller = loader.getController();
            controller.setPrimaryStage(primaryStage);

            Scene scene = primaryStage.getScene();
            if (scene == null) {
                scene = new Scene(root);
                primaryStage.setScene(scene);
            } else {
                scene.setRoot(root);
            }

            primaryStage.setTitle("Gestion des Offres");
        } catch (Exception e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Erreur",
                    "Erreur lors du chargement: " + e.getMessage());
        }
    }

    @FXML
    public void afficherSponsors(ActionEvent event) {
        try {
            if (primaryStage == null && event.getSource() instanceof Node) {
                Node node = (Node) event.getSource();
                primaryStage = (Stage) node.getScene().getWindow();
            }

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/ajouter_sponsor.fxml"));
            Parent root = loader.load();

            Scene scene = primaryStage.getScene();
            if (scene == null) {
                scene = new Scene(root);
                primaryStage.setScene(scene);
            } else {
                scene.setRoot(root);
            }

            primaryStage.setTitle("Gestion des Sponsors");
            primaryStage.show();
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Erreur", "Impossible d'ouvrir la page des sponsors: " + e.getMessage());
        }
    }

    @FXML
    public void afficherCommandes(ActionEvent actionEvent) {
        try {
            if (primaryStage == null && actionEvent.getSource() instanceof Node) {
                Node node = (Node) actionEvent.getSource();
                primaryStage = (Stage) node.getScene().getWindow();
            }

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/ListeCommande.fxml"));
            Parent root = loader.load();

            Scene scene = new Scene(root);
            primaryStage.setScene(scene);
            primaryStage.setTitle("Liste des Commandes");
            primaryStage.show();
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Erreur", "Impossible de charger la page des commandes: " + e.getMessage());
        }
    }

    @FXML
    public void afficherFormation(ActionEvent actionEvent) {
        try {
            URL fxmlUrl = getClass().getResource("/gui/formationManagement.fxml");
            if (fxmlUrl == null) {
                throw new IOException("Fichier FXML introuvable");
            }

            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent root = loader.load();

            if (primaryStage == null) {
                primaryStage = (Stage) ((Node) actionEvent.getSource()).getScene().getWindow();
            }

            FormationManagementController controller = loader.getController();
            controller.setPrimaryStage(primaryStage);

            Scene scene = primaryStage.getScene();
            if (scene == null) {
                scene = new Scene(root);
                primaryStage.setScene(scene);
            } else {
                scene.setRoot(root);
            }

            primaryStage.setTitle("Gestion des Formation");
        } catch (Exception e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Erreur",
                    "Erreur lors du chargement: " + e.getMessage());
        }
    }

    @FXML
    public void afficherCategorie(ActionEvent actionEvent) {
        try {
            URL fxmlUrl = getClass().getResource("/gui/categorieManagement.fxml");
            if (fxmlUrl == null) {
                throw new IOException("Fichier FXML introuvable");
            }

            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent root = loader.load();

            if (primaryStage == null) {
                primaryStage = (Stage) ((Node) actionEvent.getSource()).getScene().getWindow();
            }

            CategorieManagementController controller = loader.getController();
            controller.setPrimaryStage(primaryStage);

            Scene scene = primaryStage.getScene();
            if (scene == null) {
                scene = new Scene(root);
                primaryStage.setScene(scene);
            } else {
                scene.setRoot(root);
            }

            primaryStage.setTitle("Gestion des Categorie");
        } catch (Exception e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Erreur",
                    "Erreur lors du chargement: " + e.getMessage());
        }
    }

    @FXML
    public void afficherInscription(ActionEvent actionEvent) {
        try {
            URL fxmlUrl = getClass().getResource("/gui/listFormationInscritBack.fxml");
            if (fxmlUrl == null) {
                throw new IOException("Fichier FXML introuvable");
            }

            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent root = loader.load();

            if (primaryStage == null) {
                primaryStage = (Stage) ((Node) actionEvent.getSource()).getScene().getWindow();
            }

            listFormationInscritBackController controller = loader.getController();
            controller.setPrimaryStage(primaryStage);

            Scene scene = primaryStage.getScene();
            if (scene == null) {
                scene = new Scene(root);
                primaryStage.setScene(scene);
            } else {
                scene.setRoot(root);
            }

            primaryStage.setTitle("Gestion des Inscription");
        } catch (Exception e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Erreur",
                    "Erreur lors du chargement: " + e.getMessage());
        }
    }

    @FXML
    public void afficherRendezVous(ActionEvent actionEvent) {
        try {
            URL fxmlUrl = getClass().getResource("/RendezVousList.fxml");
            if (fxmlUrl == null) {
                throw new IOException("Fichier FXML introuvable");
            }

            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent root = loader.load();

            if (primaryStage == null) {
                primaryStage = (Stage) ((Node) actionEvent.getSource()).getScene().getWindow();
            }

            RendezVousListController controller = loader.getController();
            controller.setPrimaryStage(primaryStage);

            Scene scene = primaryStage.getScene();
            if (scene == null) {
                scene = new Scene(root);
                primaryStage.setScene(scene);
            } else {
                scene.setRoot(root);
            }

            primaryStage.setTitle("Gestion des RendezVous");
        } catch (Exception e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Erreur",
                    "Erreur lors du chargement: " + e.getMessage());
        }
    }

    @FXML
    public void afficherService(ActionEvent actionEvent) {
        try {
            URL fxmlUrl = getClass().getResource("/Service.fxml");
            if (fxmlUrl == null) {
                throw new IOException("Fichier FXML introuvable");
            }

            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent root = loader.load();

            if (primaryStage == null) {
                primaryStage = (Stage) ((Node) actionEvent.getSource()).getScene().getWindow();
            }

            ServiceController controller = loader.getController();
            controller.setPrimaryStage(primaryStage);

            Scene scene = primaryStage.getScene();
            if (scene == null) {
                scene = new Scene(root);
                primaryStage.setScene(scene);
            } else {
                scene.setRoot(root);
            }

            primaryStage.setTitle("Gestion des Service");
        } catch (Exception e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Erreur",
                    "Erreur lors du chargement: " + e.getMessage());
        }
    }

    @FXML
    public void afficherStatistique(ActionEvent actionEvent) {
        try {
            if (primaryStage == null && actionEvent.getSource() instanceof Node) {
                Node node = (Node) actionEvent.getSource();
                primaryStage = (Stage) node.getScene().getWindow();
            }

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/statistiques.fxml"));
            Parent root = loader.load();

            Scene scene = primaryStage.getScene();
            if (scene == null) {
                scene = new Scene(root);
                primaryStage.setScene(scene);
            } else {
                scene.setRoot(root);
            }

            primaryStage.setTitle("Statistiques");
            primaryStage.show();
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Erreur", "Impossible de charger la page des stats: " + e.getMessage());
        }
    }

    @FXML
    public void afficherReclamation(ActionEvent actionEvent) {
        try {
            URL fxmlUrl = getClass().getResource("/Reclamation/IndexReclamation.fxml");
            if (fxmlUrl == null) {
                throw new IOException("Fichier FXML introuvable");
            }

            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent root = loader.load();

            if (primaryStage == null) {
                primaryStage = (Stage) ((Node) actionEvent.getSource()).getScene().getWindow();
            }

            ReclamationIndexController controller = loader.getController();
            controller.setPrimaryStage(primaryStage);

            Scene scene = primaryStage.getScene();
            if (scene == null) {
                scene = new Scene(root);
                primaryStage.setScene(scene);
            } else {
                scene.setRoot(root);
            }

            primaryStage.setTitle("Gestion de reclamation");
        } catch (Exception e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Erreur",
                    "Erreur lors du chargement: " + e.getMessage());
        }
    }

    @FXML
    public void afficherStatistiques(ActionEvent actionEvent) {
        try {
            if (primaryStage == null && actionEvent.getSource() instanceof Node) {
                Node node = (Node) actionEvent.getSource();
                primaryStage = (Stage) node.getScene().getWindow();
            }

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/statistique.fxml"));
            Parent root = loader.load();

            Scene scene = primaryStage.getScene();
            if (scene == null) {
                scene = new Scene(root);
                primaryStage.setScene(scene);
            } else {
                scene.setRoot(root);
            }

            primaryStage.setTitle("Statistiques");
            primaryStage.show();
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Erreur", "Impossible de charger la page des stats: " + e.getMessage());
        }
    }

    private void loadContent(String fxmlPath, String title) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();
            contentPane.getChildren().setAll(root);
            AnchorPane.setTopAnchor(root, 0.0);
            AnchorPane.setBottomAnchor(root, 0.0);
            AnchorPane.setLeftAnchor(root, 0.0);
            AnchorPane.setRightAnchor(root, 0.0);
            if (primaryStage != null) {
                primaryStage.setTitle(title);
            } else {
                System.err.println("Warning: primaryStage is null, cannot set title: " + title);
            }
        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "Erreur", "Impossible de charger la page: " + e.getMessage());
        }
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}