package tn.esprit.controllers.reclamation;

import javafx.animation.FadeTransition;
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
import tn.esprit.entities.Reclamation;
import services.ReclamationService;
import util.SessionManager;

import java.io.IOException;
import java.net.URL;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ResourceBundle;

public class ReclamationIndexController implements Initializable {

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

    @FXML private TextField searchField;
    @FXML private ComboBox<String> filterCombo;
    @FXML private TilePane reclamationCardsContainer;
    @FXML private Pagination pagination;

    private ReclamationService reclamationService;
    private static final int ITEMS_PER_PAGE = 6;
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

    public void setPrimaryStage(Stage primaryStage) {
        this.primaryStage = primaryStage;
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        reclamationService = new ReclamationService();

        // Initialize sub-menus
        initializeGestionOffreSubMenu();
        initializeGestionRendezVousSubMenu();
        initializeGestionFormationSubMenu();
        initializeGestionReclamationSubMenu();

        // Set up filter options
        filterCombo.getItems().addAll("Toutes", "En attente", "Résolues");
        filterCombo.setValue("Toutes");

        // Add listeners
        searchField.textProperty().addListener((obs, oldVal, newVal) -> loadReclamations());
        filterCombo.valueProperty().addListener((obs, oldVal, newVal) -> loadReclamations());

        // Set up pagination
        pagination.currentPageIndexProperty().addListener((obs, oldVal, newVal) -> loadReclamations());

        // Load initial data
        loadReclamations();

        // Initialize navigation
        navVisible = true;
        navButtonsContainer.setOpacity(1.0);
        navButtonsContainer.setDisable(false);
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
        reclamationBtn.setOnAction(e -> loadReclamations());

        gestionReclamationSubMenu.getChildren().add(reclamationBtn);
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

    private void loadReclamations() {
        try {
            reclamationCardsContainer.getChildren().clear();

            List<Reclamation> reclamations;
            try {
                reclamations = reclamationService.getAll();
            } catch (RuntimeException e) {
                showAlert(Alert.AlertType.ERROR, "Erreur de Connexion",
                        "Impossible de charger les réclamations: erreur de connexion à la base de données.");
                VBox errorCard = createErrorCard("Impossible de charger les réclamations",
                        "Une erreur de connexion à la base de données s'est produite. Veuillez vérifier votre connexion et réessayer.");
                reclamationCardsContainer.getChildren().add(errorCard);
                pagination.setPageCount(1);
                return;
            }

            String searchText = searchField.getText().toLowerCase();
            String filterValue = filterCombo.getValue();

            // Apply filtering
            reclamations = reclamations.stream()
                    .filter(r -> r.getName().toLowerCase().contains(searchText) || r.getType().toLowerCase().contains(searchText))
                    .filter(r -> {
                        if (filterValue.equals("En attente")) return r.getDateResolution() == null;
                        if (filterValue.equals("Résolues")) return r.getDateResolution() != null;
                        return true;
                    })
                    .toList();

            // Calculate pagination
            int totalItems = reclamations.size();
            int totalPages = (int) Math.ceil((double) totalItems / ITEMS_PER_PAGE);
            pagination.setPageCount(Math.max(1, totalPages));

            int startIndex = pagination.getCurrentPageIndex() * ITEMS_PER_PAGE;
            int endIndex = Math.min(startIndex + ITEMS_PER_PAGE, totalItems);

            if (totalItems == 0) {
                VBox noDataCard = createErrorCard("Aucune réclamation",
                        "Aucune réclamation n'a été trouvée. Vous pouvez créer une nouvelle réclamation.");
                reclamationCardsContainer.getChildren().add(noDataCard);
                return;
            }

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

            for (int i = startIndex; i < endIndex; i++) {
                Reclamation reclamation = reclamations.get(i);
                VBox card = createReclamationCard(reclamation);
                reclamationCardsContainer.getChildren().add(card);
            }
        } catch (Exception e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Erreur", "Impossible de charger les réclamations: " + e.getMessage());
        }
    }

    private VBox createReclamationCard(Reclamation reclamation) {
        VBox card = new VBox();
        card.getStyleClass().add("reclamation-card");
        card.setStyle("-fx-background-color: white; -fx-background-radius: 8px; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 10, 0, 0, 3); -fx-padding: 15; -fx-spacing: 10; -fx-pref-width: 350; -fx-pref-height: 200;");

        Label titleLabel = new Label(reclamation.getName());
        titleLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 18px;");

        Label typeLabel = new Label(reclamation.getType());
        typeLabel.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 14px;");

        HBox statusBox = new HBox();
        statusBox.setSpacing(5);

        Circle statusCircle = new Circle(5);
        boolean isResolved = reclamation.getDateResolution() != null;
        statusCircle.setStyle("-fx-fill: " + (isResolved ? "#4CAF50" : "#FFA500"));

        Label statusLabel = new Label(isResolved ? "Résolu" : "En attente");
        statusLabel.setStyle("-fx-text-fill: " + (isResolved ? "#4CAF50" : "#FFA500") + "; -fx-font-weight: bold;");

        statusBox.getChildren().addAll(statusCircle, statusLabel);

        Label dateLabel = new Label("Soumis le: " + reclamation.getDateSoumission().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        dateLabel.setStyle("-fx-text-fill: #7f8c8d;");

        Button viewButton = new Button("Voir détails");
        viewButton.setStyle("-fx-background-color: #4267B2; -fx-text-fill: white; -fx-font-weight: bold;");
        viewButton.setOnAction(e -> viewReclamationDetails(reclamation.getId()));

        card.getChildren().addAll(titleLabel, typeLabel, statusBox, dateLabel, new Region(), viewButton);
        VBox.setVgrow(card.getChildren().get(4), Priority.ALWAYS);

        return card;
    }

    private void viewReclamationDetails(int reclamationId) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Reclamation/ShowReclamation.fxml"));
            Parent root = loader.load();

            ShowReclamationController controller = loader.getController();
            controller.loadReclamation(reclamationId);

            Stage stage = (Stage) reclamationCardsContainer.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Détails de la réclamation");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Erreur", "Impossible d'afficher les détails de la réclamation: " + e.getMessage());
        }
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
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/admin_dashboard.fxml"));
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

    private class Circle extends Region {
        private final double radius;

        public Circle(double radius) {
            this.radius = radius;
            setPrefSize(radius * 2, radius * 2);
            setMinSize(radius * 2, radius * 2);
            setMaxSize(radius * 2, radius * 2);
        }
    }

    private VBox createErrorCard(String title, String message) {
        VBox card = new VBox(15);
        card.setStyle("-fx-background-color: #f8d7da; -fx-padding: 25; -fx-background-radius: 8px; " +
                "-fx-border-color: #f5c6cb; -fx-border-radius: 8px; -fx-alignment: center; " +
                "-fx-min-width: 500; -fx-min-height: 200;");

        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 18px; -fx-text-fill: #721c24;");

        Label messageLabel = new Label(message);
        messageLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #721c24; -fx-wrap-text: true; -fx-text-alignment: center;");

        Button retryButton = new Button("Réessayer");
        retryButton.setStyle("-fx-background-color: #dc3545; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 20;");
        retryButton.setOnAction(e -> loadReclamations());

        card.getChildren().addAll(titleLabel, messageLabel, new Region(), retryButton);
        VBox.setVgrow(card.getChildren().get(2), Priority.ALWAYS);

        return card;
    }
}